# Logs Screen Mockup

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │ ← Activity Logs                     ⋮   │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  Filter: All Resources     ▼            │   │
│  │                                         │   │
│  │  Date Range: Last 24 hours  ▼           │   │
│  │                                         │   │
│  │  Search...                              │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  Today                                          │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  📷 Camera                              │   │
│  │  Instagram                              │   │
│  │  2:45 PM - 2:47 PM (2m)                │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  📍 Location                            │   │
│  │  Google Maps                            │   │
│  │  2:30 PM - 2:40 PM (10m)               │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  🎤 Microphone                          │   │
│  │  WhatsApp                               │   │
│  │  1:15 PM - 1:20 PM (5m)                │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  Yesterday                                      │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  📁 Storage                             │   │
│  │  Gallery                                │   │
│  │  8:20 PM - 8:22 PM (2m)                │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │ Dashboard │ Logs │ Apps │ Settings      │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
└─────────────────────────────────────────────────┘
```

## Design Elements

### Colors
- **Primary**: #1976D2 (Blue)
- **Secondary**: #4CAF50 (Green)
- **Background**: #F5F5F5 (Light theme) / #121212 (Dark theme)
- **Card Background**: #FFFFFF (Light theme) / #1E1E1E (Dark theme)
- **Text**: #212121 (Light theme) / #FFFFFF (Dark theme)
- **Accent**: #03DAC6
- **Resource Icons**:
  - Camera: #F44336 (Red)
  - Microphone: #FF9800 (Orange)
  - Location: #2196F3 (Blue)
  - Storage: #9C27B0 (Purple)

### Typography
- **App Bar Title**: Roboto Bold, 20sp
- **Filter Labels**: Roboto Medium, 14sp
- **Section Headers**: Roboto Medium, 16sp
- **App Names**: Roboto Medium, 16sp
- **Timestamps**: Roboto Regular, 14sp
- **Bottom Navigation**: Roboto Medium, 12sp

### Components
1. **App Bar**: Material Design top app bar with back button, title, and menu
2. **Filter Section**: Dropdown selectors for resource type and date range with search bar
3. **Date Headers**: Sticky headers grouping logs by date
4. **Log Cards**: Individual cards for each resource access event
5. **Bottom Navigation**: Material Design bottom navigation bar with 4 destinations

### Interactions
1. **Back Button**: Returns to previous screen
2. **Menu Button**: Opens overflow menu with export and additional options
3. **Resource Filter**: Dropdown to filter by camera, microphone, location, or storage
4. **Date Range Filter**: Dropdown to select time period (24h, 7d, 30d, custom)
5. **Search Bar**: Filters logs by app name or other criteria
6. **Log Cards**: Tapping opens detailed view with additional information
7. **Bottom Navigation**: Switches between main app sections

### Accessibility Features
1. Content descriptions for all interactive elements
2. Sufficient color contrast for text readability
3. Support for screen readers
4. Touch targets of at least 48dp

### Responsive Behavior
- Cards adjust width based on screen size
- On larger screens, may display in a two-column layout
- Filter section collapses to icons on smaller screens
- Scrollable content with sticky date headers
