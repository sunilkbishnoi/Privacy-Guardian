# App Permissions Screen Mockup

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │ ← App Permissions                    ⋮   │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  Filter: All Permissions     ▼          │   │
│  │                                         │   │
│  │  Sort by: Risk Level         ▼          │   │
│  │                                         │   │
│  │  Search...                              │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  High Risk                                      │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  Instagram                              │   │
│  │  📷 Camera  📍 Location  🎤 Microphone  │   │
│  │                                         │   │
│  │  Last used: 2:45 PM today               │   │
│  │                                    >    │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  TikTok                                 │   │
│  │  📷 Camera  📍 Location  🎤 Microphone  │   │
│  │                                         │   │
│  │  Last used: Yesterday                   │   │
│  │                                    >    │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  Medium Risk                                    │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  WhatsApp                               │   │
│  │  📷 Camera  🎤 Microphone               │   │
│  │                                         │   │
│  │  Last used: 1:15 PM today               │   │
│  │                                    >    │   │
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
- **Risk Levels**:
  - High: #F44336 (Red)
  - Medium: #FF9800 (Orange)
  - Low: #4CAF50 (Green)
- **Resource Icons**:
  - Camera: #F44336 (Red)
  - Microphone: #FF9800 (Orange)
  - Location: #2196F3 (Blue)
  - Storage: #9C27B0 (Purple)

### Typography
- **App Bar Title**: Roboto Bold, 20sp
- **Filter Labels**: Roboto Medium, 14sp
- **Risk Headers**: Roboto Medium, 16sp
- **App Names**: Roboto Medium, 16sp
- **Permission Details**: Roboto Regular, 14sp
- **Bottom Navigation**: Roboto Medium, 12sp

### Components
1. **App Bar**: Material Design top app bar with back button, title, and menu
2. **Filter Section**: Dropdown selectors for permission type and sort order with search bar
3. **Risk Headers**: Sticky headers grouping apps by risk level
4. **App Cards**: Individual cards for each app with permission icons
5. **Bottom Navigation**: Material Design bottom navigation bar with 4 destinations

### Interactions
1. **Back Button**: Returns to previous screen
2. **Menu Button**: Opens overflow menu with additional options
3. **Permission Filter**: Dropdown to filter by camera, microphone, location, or storage
4. **Sort Dropdown**: Options to sort by risk level, last used, or alphabetically
5. **Search Bar**: Filters apps by name
6. **App Cards**: Tapping chevron opens detailed view with permission management options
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
- Scrollable content with sticky risk level headers
