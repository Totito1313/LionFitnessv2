"""
SVG to Android Vector Drawable Converter - v2
Properly scales all content to 24x24 viewport
"""

import os
import re
import xml.etree.ElementTree as ET
from pathlib import Path
from xml.dom import minidom
import math

def extract_viewbox(svg_root):
    """Extract viewBox dimensions from SVG"""
    viewbox = svg_root.get('viewBox', '0 0 24 24')
    parts = viewbox.split()
    if len(parts) == 4:
        return float(parts[0]), float(parts[1]), float(parts[2]), float(parts[3])
    return 0, 0, 24, 24

def get_attr(elem, attr, default='0'):
    """Get attribute value, handling namespaces"""
    val = elem.get(attr)
    if val is None:
        val = elem.get('{http://www.w3.org/2000/svg}' + attr)
    return val if val is not None else default

def extract_icon_number(filename):
    """Extract icon number from filename patterns like:
    - SamsungRecurso 909IC.svg (old format)
    - icRecurso 1278LionFitness.svg (new format)
    """
    # Try new format first: icRecurso 1278LionFitness.svg
    match = re.search(r'icRecurso\s*(\d+)LionFitness\.svg$', filename)
    if match:
        return match.group(1)
    
    # Try old format: SamsungRecurso 909IC.svg
    match = re.search(r'(\d+)IC\.svg$', filename)
    if match:
        return match.group(1)
    
    return None

def scale_path_data(path_data, scale_x, scale_y, offset_x=0, offset_y=0):
    """Scale all coordinates in path data string"""
    # Regex to match path commands and their parameters
    # Commands: M, m, L, l, H, h, V, v, C, c, S, s, Q, q, T, t, A, a, Z, z
    
    result = []
    # Split by command letters but keep the letters
    tokens = re.split(r'([MmLlHhVvCcSsQqTtAaZz])', path_data)
    
    i = 0
    while i < len(tokens):
        token = tokens[i].strip()
        if not token:
            i += 1
            continue
            
        if token in 'MmLlHhVvCcSsQqTtAaZz':
            command = token
            result.append(command)
            i += 1
            
            if i < len(tokens):
                params_str = tokens[i].strip()
                if params_str and params_str not in 'MmLlHhVvCcSsQqTtAaZz':
                    # Parse and scale the parameters
                    scaled_params = scale_command_params(command, params_str, scale_x, scale_y, offset_x, offset_y)
                    result.append(scaled_params)
                    i += 1
        else:
            # Orphan numbers without command (continuation)
            result.append(token)
            i += 1
    
    return ''.join(result)

def parse_svg_numbers(params_str):
    """
    Parse SVG path numbers handling compact formats.
    SVG allows compact notation like "1.2.3" meaning "1.2" and "0.3"
    and "-5-3" meaning "-5" and "-3"
    """
    numbers = []
    i = 0
    s = params_str.replace(',', ' ')
    
    while i < len(s):
        # Skip whitespace
        while i < len(s) and s[i] in ' \t\n\r':
            i += 1
        if i >= len(s):
            break
            
        # Start of a number
        num_start = i
        
        # Handle optional leading minus
        if s[i] == '-' or s[i] == '+':
            i += 1
        
        # Read digits before decimal
        has_decimal = False
        while i < len(s) and s[i].isdigit():
            i += 1
            
        # Handle decimal point
        if i < len(s) and s[i] == '.':
            has_decimal = True
            i += 1
            # Read digits after decimal
            while i < len(s) and s[i].isdigit():
                i += 1
        
        # Handle exponent
        if i < len(s) and s[i] in 'eE':
            i += 1
            if i < len(s) and s[i] in '+-':
                i += 1
            while i < len(s) and s[i].isdigit():
                i += 1
        
        if i > num_start:
            num_str = s[num_start:i]
            try:
                numbers.append(float(num_str))
            except ValueError:
                pass  # Skip invalid numbers
                
        # Check for another decimal point (compact notation like "1.2.3")
        # If next char is a dot followed by digit, it starts a new number (0.something)
        if i < len(s) and s[i] == '.' and i + 1 < len(s) and s[i+1].isdigit():
            # This is a new number starting with 0.xxx
            # The parser will handle it in the next iteration
            pass
        elif i < len(s) and s[i] not in ' \t\n\r-+.' and not s[i].isdigit():
            i += 1  # Skip unknown char
    
    return numbers

def scale_command_params(command, params_str, scale_x, scale_y, offset_x, offset_y):
    """Scale parameters based on command type"""
    numbers = parse_svg_numbers(params_str)
    
    if not numbers:
        return params_str
    
    scaled = []
    cmd_upper = command.upper()
    is_relative = command.islower()
    
    if cmd_upper in ['M', 'L', 'T']:
        # (x,y) pairs - absolute needs offset, relative just scale
        for i in range(0, len(numbers), 2):
            if i + 1 < len(numbers):
                x = numbers[i] * scale_x + (offset_x if not is_relative else 0)
                y = numbers[i+1] * scale_y + (offset_y if not is_relative else 0)
                scaled.extend([x, y])
    elif cmd_upper == 'H':
        # Horizontal line - x only
        for n in numbers:
            x = n * scale_x + (offset_x if not is_relative else 0)
            scaled.append(x)
    elif cmd_upper == 'V':
        # Vertical line - y only
        for n in numbers:
            y = n * scale_y + (offset_y if not is_relative else 0)
            scaled.append(y)
    elif cmd_upper in ['C']:
        # Cubic bezier: (x1,y1 x2,y2 x,y)
        for i in range(0, len(numbers), 6):
            for j in range(6):
                if i + j < len(numbers):
                    if j % 2 == 0:  # x coordinate
                        scaled.append(numbers[i+j] * scale_x + (offset_x if not is_relative else 0))
                    else:  # y coordinate
                        scaled.append(numbers[i+j] * scale_y + (offset_y if not is_relative else 0))
    elif cmd_upper in ['S', 'Q']:
        # Smooth cubic or Quadratic: pairs of (x,y)
        for i in range(0, len(numbers), 2):
            if i + 1 < len(numbers):
                x = numbers[i] * scale_x + (offset_x if not is_relative else 0)
                y = numbers[i+1] * scale_y + (offset_y if not is_relative else 0)
                scaled.extend([x, y])
    elif cmd_upper == 'A':
        # Arc: (rx ry angle large-arc sweep x y)
        for i in range(0, len(numbers), 7):
            if i + 6 < len(numbers):
                scaled.append(numbers[i] * scale_x)     # rx
                scaled.append(numbers[i+1] * scale_y)   # ry  
                scaled.append(numbers[i+2])             # angle (no scale)
                scaled.append(numbers[i+3])             # large-arc flag
                scaled.append(numbers[i+4])             # sweep flag
                x = numbers[i+5] * scale_x + (offset_x if not is_relative else 0)
                y = numbers[i+6] * scale_y + (offset_y if not is_relative else 0)
                scaled.extend([x, y])
    elif cmd_upper == 'Z':
        pass  # No parameters
    else:
        # Unknown command, just scale all numbers uniformly
        scale_avg = (scale_x + scale_y) / 2
        for n in numbers:
            scaled.append(n * scale_avg)
    
    if not scaled:
        return params_str
    
    # Format numbers nicely
    return ','.join(f'{n:.2f}' for n in scaled)

def collect_paths(element, paths, ns):
    """Recursively collect all path data from SVG elements"""
    tag = element.tag.replace('{http://www.w3.org/2000/svg}', '').replace('{', '').split('}')[-1]
    
    if tag == 'path':
        d = element.get('d') or element.get('{http://www.w3.org/2000/svg}d', '')
        if d:
            paths.append(d)
    
    elif tag == 'circle':
        cx = float(get_attr(element, 'cx', '0'))
        cy = float(get_attr(element, 'cy', '0'))
        r = float(get_attr(element, 'r', '0'))
        if r > 0:
            # Convert circle to path using arcs
            path = f"M{cx-r},{cy} A{r},{r} 0 1,0 {cx+r},{cy} A{r},{r} 0 1,0 {cx-r},{cy}Z"
            paths.append(path)
    
    elif tag == 'ellipse':
        cx = float(get_attr(element, 'cx', '0'))
        cy = float(get_attr(element, 'cy', '0'))
        rx = float(get_attr(element, 'rx', '0'))
        ry = float(get_attr(element, 'ry', '0'))
        if rx > 0 and ry > 0:
            path = f"M{cx-rx},{cy} A{rx},{ry} 0 1,0 {cx+rx},{cy} A{rx},{ry} 0 1,0 {cx-rx},{cy}Z"
            paths.append(path)
    
    elif tag == 'rect':
        x = float(get_attr(element, 'x', '0'))
        y = float(get_attr(element, 'y', '0'))
        width = float(get_attr(element, 'width', '0'))
        height = float(get_attr(element, 'height', '0'))
        
        if width > 0 and height > 0:
            path = f"M{x},{y} L{x+width},{y} L{x+width},{y+height} L{x},{y+height}Z"
            paths.append(path)
    
    elif tag == 'polygon':
        points = get_attr(element, 'points', '')
        if points:
            pts = re.findall(r'[\d.]+', points)
            if len(pts) >= 4:
                path_parts = [f"M{pts[0]},{pts[1]}"]
                for i in range(2, len(pts), 2):
                    if i + 1 < len(pts):
                        path_parts.append(f"L{pts[i]},{pts[i+1]}")
                path_parts.append("Z")
                paths.append(" ".join(path_parts))
    
    elif tag == 'polyline':
        points = get_attr(element, 'points', '')
        if points:
            pts = re.findall(r'[\d.]+', points)
            if len(pts) >= 4:
                path_parts = [f"M{pts[0]},{pts[1]}"]
                for i in range(2, len(pts), 2):
                    if i + 1 < len(pts):
                        path_parts.append(f"L{pts[i]},{pts[i+1]}")
                paths.append(" ".join(path_parts))
    
    # Recursively process children
    for child in element:
        collect_paths(child, paths, ns)

def svg_to_vector_drawable(svg_path, output_path):
    """Convert an SVG file to Android Vector Drawable XML with normalized 24x24 viewport"""
    try:
        # Parse SVG
        ET.register_namespace('', 'http://www.w3.org/2000/svg')
        tree = ET.parse(svg_path)
        root = tree.getroot()
        
        # Get original viewBox
        min_x, min_y, orig_width, orig_height = extract_viewbox(root)
        
        # Collect all paths
        paths = []
        ns = {'svg': 'http://www.w3.org/2000/svg'}
        collect_paths(root, paths, ns)
        
        if not paths:
            print(f"Warning: No paths found in {svg_path}")
            return False
        
        # Calculate scale to fit in 24x24 while maintaining aspect ratio
        target_size = 24.0
        padding = 1.0  # 1 unit padding on each side
        effective_size = target_size - (padding * 2)
        
        # Calculate scale to fit content with aspect ratio preserved
        scale = min(effective_size / orig_width, effective_size / orig_height)
        
        # Calculate offset to center the content
        scaled_width = orig_width * scale
        scaled_height = orig_height * scale
        offset_x = padding + (effective_size - scaled_width) / 2 - (min_x * scale)
        offset_y = padding + (effective_size - scaled_height) / 2 - (min_y * scale)
        
        # Scale all path data
        scaled_paths = []
        for path_data in paths:
            scaled_path = scale_path_data(path_data, scale, scale, offset_x, offset_y)
            scaled_paths.append(scaled_path)
        
        # Create Android Vector Drawable XML with 24x24 viewport
        vector = ET.Element('vector')
        vector.set('xmlns:android', 'http://schemas.android.com/apk/res/android')
        vector.set('android:width', '24dp')
        vector.set('android:height', '24dp')
        vector.set('android:viewportWidth', '24')
        vector.set('android:viewportHeight', '24')
        
        # Add paths
        for path_data in scaled_paths:
            path_elem = ET.SubElement(vector, 'path')
            path_elem.set('android:fillColor', '#000000')
            path_elem.set('android:pathData', path_data)
        
        # Write output
        xml_str = ET.tostring(vector, encoding='unicode')
        # Pretty print
        dom = minidom.parseString(xml_str)
        pretty_xml = dom.toprettyxml(indent='    ')
        # Remove extra declaration line
        lines = pretty_xml.split('\n')[1:]  # Skip XML declaration
        pretty_xml = '\n'.join(lines)
        
        with open(output_path, 'w', encoding='utf-8') as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n')
            f.write(pretty_xml)
        
        return True
    except Exception as e:
        print(f"Error processing {svg_path}: {e}")
        import traceback
        traceback.print_exc()
        return False

def main():
    svg_dir = Path(r"c:\Users\Schwa\Desktop\Gym APP\LionFitnessAndroid\IconosFix")
    output_dir = Path(r"c:\Users\Schwa\Desktop\Gym APP\LionFitnessAndroid\app\src\main\res\drawable")
    
    # Create output directory if needed
    output_dir.mkdir(parents=True, exist_ok=True)
    
    svg_files = sorted(svg_dir.glob("*.svg"))
    success_count = 0
    
    icon_mapping = []  # For generating Kotlin code
    
    for svg_file in svg_files:
        icon_num = extract_icon_number(svg_file.name)
        if not icon_num:
            print(f"Skipping {svg_file.name} - no icon number found")
            continue
        
        # Create valid drawable name (lowercase, underscores)
        drawable_name = f"ic_lion_{icon_num}"
        output_path = output_dir / f"{drawable_name}.xml"
        
        if svg_to_vector_drawable(str(svg_file), str(output_path)):
            success_count += 1
            icon_mapping.append((icon_num, drawable_name))
            print(f"Converted: {svg_file.name} -> {drawable_name}.xml")
        else:
            print(f"Failed: {svg_file.name}")
    
    print(f"\nDone! Converted {success_count} of {len(svg_files)} SVG files.")
    
    # Generate Kotlin mapping code
    if icon_mapping:
        kotlin_code = generate_kotlin_code(icon_mapping)
        kotlin_path = Path(r"c:\Users\Schwa\Desktop\Gym APP\LionFitnessAndroid\app\src\main\java\com\schwarckstudio\lionfitness\ui\theme\LionIcons.kt")
        with open(kotlin_path, 'w', encoding='utf-8') as f:
            f.write(kotlin_code)
        print(f"Generated LionIcons.kt with {len(icon_mapping)} icons")

def generate_kotlin_code(icon_mapping):
    """Generate the Kotlin LionIcons object that loads drawables"""
    entries = []
    for icon_num, drawable_name in sorted(icon_mapping, key=lambda x: int(x[0])):
        entries.append(f'        "ICON_{icon_num}" to R.drawable.{drawable_name}')
    
    entries_str = ',\n'.join(entries)
    
    return f'''package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.schwarckstudio.lionfitness.R

/**
 * LionIcons - Icons for routine/program customization
 * Loaded from Android Vector Drawable resources (24x24dp normalized)
 * Total icons: {len(icon_mapping)}
 */
object LionIcons {{

    /**
     * Map of icon keys to drawable resource IDs
     */
    private val iconDrawableMap: Map<String, Int> = mapOf(
{entries_str}
    )

    /**
     * Get a drawable resource ID by its key
     */
    fun getDrawableResId(key: String): Int? = iconDrawableMap[key]

    /**
     * Get an ImageVector by its key (must be called from @Composable context)
     */
    @Composable
    fun getIcon(key: String): ImageVector? {{
        val resId = iconDrawableMap[key] ?: return null
        return ImageVector.vectorResource(id = resId)
    }}

    /**
     * Get all available icon keys
     */
    fun getAllKeys(): List<String> = iconDrawableMap.keys.toList()

    /**
     * Get all icons as key-resId pairs for the picker
     */
    fun getAllIconResIds(): List<Pair<String, Int>> = iconDrawableMap.entries.map {{ it.key to it.value }}
}}
'''

if __name__ == "__main__":
    main()
