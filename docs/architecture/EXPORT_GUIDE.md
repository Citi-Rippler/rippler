# How to Export the Architecture Diagram

This guide explains how to export the `system-overview.drawio` file to PNG or SVG formats for use in presentations, documentation, and README files.

## Option 1: Online (diagrams.net) - Recommended

1. **Open the diagram:**
   - Go to https://app.diagrams.net/
   - Click "Open Existing Diagram"
   - Select `system-overview.drawio` from this directory

2. **Export as PNG:**
   - Go to **File → Export as → PNG...**
   - Settings:
     - **Zoom**: 100%
     - **Width**: 3200px (for high resolution)
     - **Transparent Background**: ❌ (unchecked)
     - **Shadow**: ✅ (optional)
     - **Grid**: ❌ (unchecked)
   - Click **Export**
   - Save as `system-overview.png`

3. **Export as SVG:**
   - Go to **File → Export as → SVG...**
   - Settings:
     - **Include a copy of my diagram**: ✅ (checked)
     - **Transparent Background**: ❌ (unchecked)
     - **Shadow**: ✅ (optional)
     - **Embed Fonts**: ✅ (checked)
   - Click **Export**
   - Save as `system-overview.svg`

## Option 2: VS Code Extension

1. **Install the Extension:**
   - Open VS Code
   - Go to Extensions (Ctrl+Shift+X)
   - Search for "Draw.io Integration"
   - Install by hediet.vscode-drawio

2. **Open and Export:**
   - Open `system-overview.drawio` in VS Code
   - Right-click in the editor
   - Select "Export to PNG" or "Export to SVG"
   - Choose location and settings

## Option 3: Desktop Application

1. **Download draw.io Desktop:**
   - Go to https://github.com/jgraph/drawio-desktop/releases
   - Download for your OS (Windows/Mac/Linux)
   - Install the application

2. **Open and Export:**
   - Open `system-overview.drawio`
   - Go to **File → Export as → PNG/SVG**
   - Configure export settings
   - Save to this directory

## Option 4: Command Line (drawio CLI)

If you have draw.io CLI installed:

```bash
# Export to PNG
drawio -x -f png -o system-overview.png system-overview.drawio

# Export to SVG
drawio -x -f svg -o system-overview.svg system-overview.drawio

# Export with specific scale
drawio -x -f png -s 2 -o system-overview@2x.png system-overview.drawio
```

### Install draw.io CLI:

**NPM:**
```bash
npm install -g @electron/drawio
```

**Docker:**
```bash
docker run -it -v $(pwd):/data rlespinasse/drawio-cli -x -f png -o /data/system-overview.png /data/system-overview.drawio
```

## Recommended Export Settings

### For Documentation (README.md)
- **Format**: PNG
- **Resolution**: 2400px width
- **DPI**: 150
- **Background**: White
- **Purpose**: Embeddable in markdown files

### For Presentations
- **Format**: PNG
- **Resolution**: 3200px width
- **DPI**: 200
- **Background**: White or Transparent
- **Purpose**: High-quality slides

### For Web
- **Format**: SVG
- **Include diagram copy**: Yes
- **Embed fonts**: Yes
- **Purpose**: Scalable, editable web display

### For Print
- **Format**: PDF or PNG
- **Resolution**: 4800px width
- **DPI**: 300
- **Background**: White
- **Purpose**: Professional printing

## Automated Export Script

Create a script to export all formats at once:

```bash
#!/bin/bash
# export-diagram.sh

DIAGRAM="system-overview.drawio"
OUTPUT_DIR="."

# Export PNG at different resolutions
drawio -x -f png -s 1 -o "${OUTPUT_DIR}/system-overview.png" "${DIAGRAM}"
drawio -x -f png -s 2 -o "${OUTPUT_DIR}/system-overview@2x.png" "${DIAGRAM}"

# Export SVG
drawio -x -f svg -o "${OUTPUT_DIR}/system-overview.svg" "${DIAGRAM}"

# Export PDF
drawio -x -f pdf -o "${OUTPUT_DIR}/system-overview.pdf" "${DIAGRAM}"

echo "✅ Exports complete!"
```

Make it executable:
```bash
chmod +x export-diagram.sh
./export-diagram.sh
```

## Using Exported Images

### In Markdown (README.md)
```markdown
![Rippler Architecture](docs/architecture/system-overview.png)
```

### In HTML
```html
<img src="docs/architecture/system-overview.svg" alt="Rippler Architecture" width="100%">
```

### In Documentation (Docusaurus)
```jsx
import SystemArchitecture from '@site/static/img/system-overview.svg';

<SystemArchitecture />
```

## Troubleshooting

### Issue: Exported image is blurry
**Solution**: Increase the scale/width in export settings (try 2x or 3x)

### Issue: Fonts don't match
**Solution**: Enable "Embed Fonts" in SVG export settings

### Issue: File size too large
**Solution**: 
- Use SVG instead of high-res PNG
- Optimize PNG with tools like `pngquant`
- Compress PDF with `ghostscript`

### Issue: Colors look different
**Solution**: Ensure color profile is set to sRGB in export settings

## Optimization

### Optimize PNG
```bash
# Install pngquant
sudo apt-get install pngquant

# Optimize
pngquant --quality=80-90 system-overview.png -o system-overview-optimized.png
```

### Optimize SVG
```bash
# Install svgo
npm install -g svgo

# Optimize
svgo system-overview.svg -o system-overview-optimized.svg
```

## Best Practices

1. **Version Control**: Commit both .drawio and exported images
2. **Naming**: Use consistent naming (system-overview.drawio → system-overview.png)
3. **Update**: Re-export when diagram changes
4. **Multiple Formats**: Keep both PNG (for compatibility) and SVG (for quality)
5. **Documentation**: Update README when adding new exports

## Quick Export Checklist

- [ ] Open `system-overview.drawio` in draw.io
- [ ] Export as PNG (2400px width)
- [ ] Export as SVG (with embedded fonts)
- [ ] Save exports to `/docs/architecture/`
- [ ] Update main README.md to reference diagram
- [ ] Commit all files to git
- [ ] Verify images render correctly in GitHub

## After Export

Remember to:
1. Add exported images to git
2. Update documentation to reference new images
3. Verify images display correctly in GitHub web interface
4. Test links in README files

---

**Next Steps**: After exporting, update the main project README.md to include a link to the architecture diagram for easy access by all team members.
