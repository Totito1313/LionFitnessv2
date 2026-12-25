// Deja que otra IA (Claude, ChatGPT, Cursor…) lea los entrenos de quien le dio su enlace. Solo lee, y solo lo de esa persona.
//
// El enlace acaba en una clave que la persona crea y retira en la app. Aquí no hay ninguna llave del servidor: se pide todo con la pública
// a `ai_read`, que mira de quién es la clave y devuelve lo suyo. El Diario (molestias, notas) no sale nunca.
import { createMcpHandler, McpServer } from 'npm:@modelcontextprotocol/server@2'
import { z } from 'npm:zod@4'
import names from './names.json' with { type: 'json' }

const URL_BASE = Deno.env.get('SUPABASE_URL')!
const PUBLIC_KEY = Deno.env.get('SUPABASE_ANON_KEY')!
const headers = { apikey: PUBLIC_KEY, Authorization: `Bearer ${PUBLIC_KEY}`, 'Content-Type': 'application/json' }

type Row = Record<string, unknown>
type Doc = { kind: string; id: string; data: Record<string, Row[]> }
type Lift = { exerciseId: string; name: string; sets: { kg?: number; reps?: number; rpe?: number; seconds?: number; meters?: number; warmup?: true; record?: true }[] }
type Workout = { id: string; name: string; start: number; minutes: number; note?: string; lifts: Lift[] }

class BadKey extends Error {}

async function read(key: string, kinds: string[], since = 0): Promise<Doc[]> {
  const answer = await fetch(`${URL_BASE}/rest/v1/rpc/ai_read`, { method: 'POST', headers, body: JSON.stringify({ key, kinds, since }) })
  if (answer.status === 401 || answer.status === 403) throw new BadKey()
  if (!answer.ok) throw new Error(`The server answered ${answer.status}`)
  return await answer.json()
}

const own = names as unknown as Record<string, [string, string]>

/** Los nombres: los de los ejercicios de la app vienen aquí; los del catálogo grande se piden, y los creados por la persona viajan en sus datos. */
async function namesOf(ids: string[], docs: Doc[], language: string): Promise<Map<string, string>> {
  const found = new Map<string, string>()
  for (const doc of docs) for (const list of [doc.data.exercises, doc.data.needs]) for (const row of list ?? []) if (row.id && row.name) found.set(String(row.id), String(row.name))
  for (const id of ids) if (!found.has(id) && own[id]) found.set(id, own[id][language === 'en' ? 1 : 0])
  const missing = ids.filter((id) => !found.has(id) && /^[\w-]{1,40}$/.test(id))
  if (missing.length) {
    const answer = await fetch(`${URL_BASE}/rest/v1/exercises?select=id,name&language=eq.${language}&id=in.(${missing.map((id) => `"${id}"`).join(',')})`, { headers })
    if (answer.ok) for (const row of await answer.json()) found.set(String(row.id), row.name)
  }
  return found
}

const number = (value: unknown) => (typeof value === 'number' && value > 0 ? value : undefined)
const day = (millis: number) => new Date(millis).toISOString().slice(0, 10)
const plain = (text: string) => text.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()

async function workouts(key: string, since: number, language: string): Promise<Workout[]> {
  const docs = await read(key, ['workout', 'exercise'], since)
  const trained = docs.filter((doc) => doc.kind === 'workout')
  const ids = [...new Set(trained.flatMap((doc) => (doc.data.workout_sets ?? []).map((set) => String(set.exerciseId))))]
  const called = await namesOf(ids, docs, language)
  return trained.map((doc) => {
    const session = doc.data.workout_sessions?.[0] ?? {}
    const lifts = new Map<string, Lift>()
    for (const set of (doc.data.workout_sets ?? []).toSorted((a, b) => Number(a.completedAt ?? 0) - Number(b.completedAt ?? 0) || Number(a.setNumber) - Number(b.setNumber))) {
      const id = String(set.exerciseId)
      if (!lifts.has(id)) lifts.set(id, { exerciseId: id, name: called.get(id) ?? id, sets: [] })
      lifts.get(id)!.sets.push({
        kg: number(set.weight), reps: number(set.reps), rpe: number(set.rpe), seconds: number(set.timeDuration), meters: number(set.distance),
        ...(set.type === 'WARMUP' ? { warmup: true as const } : {}), ...(set.isPersonalRecord ? { record: true as const } : {}),
      })
    }
    return { id: doc.id, name: String(session.name ?? ''), start: Number(session.startTime ?? 0), minutes: Math.round(Number(session.durationSeconds ?? 0) / 60), note: session.note ? String(session.note) : undefined, lifts: [...lifts.values()] }
  }).sort((a, b) => b.start - a.start)
}

const working = (lift: Lift) => lift.sets.filter((set) => !set.warmup)
const kilos = (lift: Lift) => Math.round(working(lift).reduce((sum, set) => sum + (set.kg ?? 0) * (set.reps ?? 0), 0))
/** La misma cuenta que hace la app: Epley, y con pocas repeticiones, que es donde acierta. */
const oneRep = (set: { kg?: number; reps?: number }) => (set.kg && set.reps && set.reps <= 12 ? (set.reps === 1 ? set.kg : set.kg * (1 + set.reps / 30)) : 0)
const answer = (value: unknown) => ({ content: [{ type: 'text' as const, text: JSON.stringify(value) }] })
const ago = (days: number) => Date.now() - days * 86_400_000

const language = z.enum(['es', 'en']).default('es').describe('Language of the exercise names')
const reads = { readOnlyHint: true, openWorldHint: false }

function build(key: string): McpServer {
  const server = new McpServer({ name: 'lionfitness', title: 'LionFitness', version: '1.0.0' }, {
    instructions: 'Strength training log of one person, read only. Weights are in kilograms. RPE goes from 1 to 10; 10 is failure. Warm-up sets are marked and do not count towards volume.',
  })
  server.registerTool('training_summary', {
    title: 'Training summary', description: 'Week by week: workouts, minutes, kilograms moved, working sets, and the exercises trained the most. Start here for an overview.', annotations: reads,
    inputSchema: z.object({ weeks: z.number().int().min(1).max(52).default(8), language }),
  }, async ({ weeks, language }) => {
    const all = await workouts(key, ago(weeks * 7), language)
    const byWeek = new Map<string, { week: string; workouts: number; minutes: number; kg: number; sets: number; records: number }>()
    const most = new Map<string, number>()
    for (const one of all) {
      const date = new Date(one.start)
      const monday = day(one.start - ((date.getUTCDay() + 6) % 7) * 86_400_000)
      const week = byWeek.get(monday) ?? { week: monday, workouts: 0, minutes: 0, kg: 0, sets: 0, records: 0 }
      week.workouts++
      week.minutes += one.minutes
      for (const lift of one.lifts) {
        week.kg += kilos(lift)
        week.sets += working(lift).length
        week.records += lift.sets.filter((set) => set.record).length
        most.set(lift.name, (most.get(lift.name) ?? 0) + working(lift).length)
      }
      byWeek.set(monday, week)
    }
    return answer({ weeks: [...byWeek.values()], most_trained: [...most].sort((a, b) => b[1] - a[1]).slice(0, 15).map(([exercise, sets]) => ({ exercise, sets })) })
  })
  server.registerTool('list_workouts', {
    title: 'Workouts', description: 'The latest workouts with every exercise and set.', annotations: reads,
    inputSchema: z.object({ days: z.number().int().min(1).max(730).default(30), limit: z.number().int().min(1).max(50).default(10), language }),
  }, async ({ days, limit, language }) => answer((await workouts(key, ago(days), language)).slice(0, limit).map((one) => ({ date: day(one.start), name: one.name, minutes: one.minutes, note: one.note, exercises: one.lifts.map(({ name, sets }) => ({ name, sets })) }))))
  server.registerTool('exercise_history', {
    title: 'History of an exercise', description: 'How one exercise has gone over time: best set, estimated one-rep max and volume of each day. Accents and case do not matter.', annotations: reads,
    inputSchema: z.object({ exercise: z.string().min(2).max(80), days: z.number().int().min(7).max(1825).default(365), language }),
  }, async ({ exercise, days, language }) => {
    const words = plain(exercise).split(/\s+/)
    const all = await workouts(key, ago(days), language)
    const matches = new Map<string, unknown[]>()
    for (const one of all) for (const lift of one.lifts) {
      if (!words.every((word) => plain(lift.name).includes(word))) continue
      const sets = working(lift)
      const best = sets.reduce((top, set) => (oneRep(set) > oneRep(top) || (!top.kg && (set.reps ?? 0) > (top.reps ?? 0)) ? set : top), sets[0] ?? {})
      if (!matches.has(lift.name)) matches.set(lift.name, [])
      matches.get(lift.name)!.push({ date: day(one.start), best, estimated_1rm: Math.round(oneRep(best) * 10) / 10 || undefined, sets: sets.length, kg: kilos(lift) })
    }
    if (!matches.size) return answer({ found: [], exercises_done: [...new Set(all.flatMap((one) => one.lifts.map((lift) => lift.name)))].slice(0, 80) })
    return answer({ found: [...matches].slice(0, 5).map(([name, history]) => ({ exercise: name, days: history.slice(0, 120) })) })
  })
  server.registerTool('list_routines', {
    title: 'Routines', description: 'The routines the person has saved, with their exercises, target reps and target weights.', annotations: reads, inputSchema: z.object({ language }),
  }, async ({ language }) => {
    const docs = await read(key, ['routine', 'exercise'])
    const routines = docs.filter((doc) => doc.kind === 'routine' && !doc.data.routines?.[0]?.isDeleted)
    const called = await namesOf([...new Set(routines.flatMap((doc) => (doc.data.routine_sets ?? []).map((set) => String(set.exerciseId))))], docs, language)
    return answer(routines.map((doc) => {
      const lifts = new Map<string, unknown[]>()
      for (const set of (doc.data.routine_sets ?? []).toSorted((a, b) => Number(a.setNumber) - Number(b.setNumber))) {
        const name = called.get(String(set.exerciseId)) ?? String(set.exerciseId)
        if (!lifts.has(name)) lifts.set(name, [])
        lifts.get(name)!.push({ reps: [number(set.repsMin), number(set.repsMax)].filter(Boolean).join('-') || undefined, kg: number(set.targetWeight), rpe: number(set.targetRpe), rest_seconds: number(set.restTimeSeconds), warmup: set.type === 'WARMUP' || undefined })
      }
      return { name: doc.data.routines?.[0]?.name, exercises: [...lifts].map(([name, sets]) => ({ name, sets })) }
    }))
  })
  server.registerTool('body_measurements', {
    title: 'Body measurements', description: 'Body weight, body fat and girths by day. Weight in kilograms, girths in centimetres.', annotations: reads, inputSchema: z.object({ days: z.number().int().min(7).max(1825).default(180) }),
  }, async ({ days }) => {
    const from = Math.floor(ago(days) / 86_400_000)
    const rows = (await read(key, ['measure'])).flatMap((doc) => doc.data.body_measurements ?? []).filter((row) => Number(row.day) >= from)
    const byMetric: Record<string, { date: string; value: number }[]> = {}
    for (const row of rows.sort((a, b) => Number(a.day) - Number(b.day))) (byMetric[String(row.metric).toLowerCase()] ??= []).push({ date: day(Number(row.day) * 86_400_000), value: Number(row.value) })
    return answer(byMetric)
  })
  return server
}

Deno.serve(async (request) => {
  const key = (request.headers.get('Authorization')?.match(/^Bearer (lion_\w+)$/)?.[1] ?? new URL(request.url).pathname.split('/').findLast((part) => part.startsWith('lion_')) ?? '').slice(0, 100)
  const refused = () => new Response(JSON.stringify({ error: 'This link is not valid any more. Create a new one in LionFitness.' }), { status: 401, headers: { 'Content-Type': 'application/json' } })
  if (!key) return refused()
  try {
    await read(key, [])
  } catch (e) {
    if (e instanceof BadKey) return refused()
    return new Response(JSON.stringify({ error: 'Try again in a while.' }), { status: 503, headers: { 'Content-Type': 'application/json' } })
  }
  return createMcpHandler(() => build(key)).fetch(request)
})
