# UI设计 Skill

## Purpose
Apply consistent visual design to enterprise management interfaces. Covers color palettes, typography, spacing, chart styling, and form/table design patterns.

## When to Use
- Styling any EMS page or component
- User says "UI design", "界面设计", "styling", "美化"
- Creating new chart visualizations
- Ensuring visual consistency across pages

## Design Tokens

### Color Palette
```scss
// Primary
$primary: #409EFF;
$primary-light: #79bbff;
$primary-dark: #337ecc;

// Status Colors
$success: #67C23A;
$warning: #E6A23C;
$danger: #F56C6C;
$info: #909399;

// Neutral
$text-primary: #303133;
$text-regular: #606266;
$text-secondary: #909399;
$text-placeholder: #C0C4CC;
$border: #DCDFE6;
$background: #F5F7FA;

// Chart Colors (color-blind friendly)
$chart-palette: [
  #5470C6, #91CC75, #FAC858, #EE6666, #73C0DE,
  #3BA272, #FC8452, #9A60B4, #EA7CCC, #48C9B0
];
```

### Typography
```scss
$font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', sans-serif;
$font-size-xs: 12px;    // Labels, badges
$font-size-sm: 13px;    // Secondary text
$font-size-base: 14px;  // Body, table cells
$font-size-lg: 16px;    // Subtitles
$font-size-xl: 20px;    // Page titles
$font-size-xxl: 24px;   // Dashboard numbers
```

### Spacing (8px grid)
```scss
$spacing-xs: 4px;
$spacing-sm: 8px;
$spacing-md: 16px;
$spacing-lg: 24px;
$spacing-xl: 32px;
```

### Dashboard Card Design
```
+----------------------------------+
|  Icon   Title                    |
|         12,580  ↑12%            |
|         Subtitle                |
+----------------------------------+
```
- Card height: 120px
- Title: $font-size-sm, $text-secondary
- Number: $font-size-xxl, bold, $text-primary
- Trend indicator: green up arrow, red down arrow

### ECharts Styling Standards
```typescript
const CHART_BASE_OPTIONS = {
  // Clean grid
  grid: { top: 50, right: 20, bottom: 30, left: 50 },
  // Subtle tooltip
  tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.95)', borderColor: '#DCDFE6', textStyle: { color: '#303133' } },
  // Clean legend
  legend: { bottom: 0, textStyle: { fontSize: 12, color: '#606266' } },
  // Animation
  animationDuration: 800,
  animationEasing: 'cubicOut'
}
```

### Form Design Standards
- Label width: 100px (Chinese), right-aligned
- Input width: consistent within form, min 200px
- Required indicator: red asterisk before label
- Validation: inline below field, red text 12px
- Button alignment: right-aligned in dialog footer

### Table Design Standards
- Header: background #F5F7FA, font-weight 500
- Row hover: background #F5F7FA
- Action column: fixed right, width 180px
- Status tags: el-tag with type (success/warning/danger/info)
- Empty state: centered el-empty component

### States to Cover for Every Page
1. **Ideal**: Full data, normal rendering
2. **Loading**: Skeleton screens or v-loading
3. **Empty**: No data exists (first use)
4. **No Results**: Filter returns zero matches
5. **Error**: API failure with retry option
6. **Partial**: Some data sections available, others failed
