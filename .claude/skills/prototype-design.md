# 原型设计 Skill

## Purpose
Guide the creation of wireframes and interactive prototypes for EMS pages using Element Plus component patterns. Focus on layout structure, component selection, and interaction flow.

## When to Use
- Designing a new page or module
- User says "prototype", "原型", "wireframe", "mockup"
- Before writing frontend code for a new feature
- When evaluating different UI layouts

## Design System

### Layout Framework
```
el-container (full height)
├── el-aside (sidebar, collapsible, width: 220px collapsed: 64px)
│   ├── Logo area (height: 60px)
│   └── el-menu (vertical, router mode)
├── el-container
│   ├── el-header (height: 60px)
│   │   ├── Breadcrumb (left)
│   │   └── User info (right)
│   └── el-main (padding: 20px)
│       └── <router-view />
```

### Component Selection Guide

| Use Case | Component | Why |
|----------|-----------|-----|
| Data listing with actions | el-table | Pagination, sorting, selection built-in |
| Form input (add/edit) | el-dialog + el-form | Modal context, validation integration |
| Detail view | el-drawer | Side panel, doesn't lose list context |
| Confirm destructive action | ElMessageBox.confirm | Standard pattern, accessible |
| Tree/hierarchy display | el-tree | Department hierarchy |
| Cascading selection | el-cascader | Department picker |
| Status/type display | el-tag | Color-coded, scannable |
| Loading state | v-loading directive | Table/container level |
| Empty state | el-empty | When no data matches filter |
| Error state | el-alert | Inline error communication |

### Page Template
```markdown
# Page: [Page Name]
**Route**: /[path]
**Purpose**: [One-line description]

## Layout
- Header: breadcrumb + [actions]
- Main content area

## Component Tree
1. Search/Filter Bar (top)
   - Filter fields: [list with component types]
   - Action buttons: Search, Reset, Add

2. Data Display (middle)
   - Table columns: [column name, width, sortable, formatter]
   - Row actions: View, Edit, Delete
   - Pagination: bottom-right

3. Modals/Drawers (conditional)
   - Add/Edit form: el-dialog
   - Detail view: el-drawer

## Interaction Flow
1. Page load → show loading → fetch data → render table
2. Search → update filters → refetch page 1
3. Add → open dialog → fill form → submit → success toast → close → refetch
4. Edit → open dialog (prefilled) → modify → submit → success → close → refetch
5. Delete → confirm dialog → confirm → success → refetch
6. View → open drawer → fetch detail → render tabs/sections

## States
- **Loading**: Skeleton or v-loading on table
- **Empty**: el-empty with "暂无数据" message
- **Error**: el-alert with retry button
- **No results**: "未找到匹配的员工" with clear filter link
```

### Responsive Breakpoints
- ≥1920px: Full layout, all columns visible
- 1366-1919px: Collapse sidebar by default, hide secondary columns
- <1366px: Auto-collapse sidebar, table with horizontal scroll
