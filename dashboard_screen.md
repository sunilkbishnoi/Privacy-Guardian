# Dashboard Screen Mockup

```
┌─────────────────────────────────────────────────┐
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │ Privacy Guardian                    ⋮   │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  Privacy Score                          │   │
│  │                                         │   │
│  │         ┌───────────────┐               │   │
│  │         │               │               │   │
│  │         │      85       │               │   │
│  │         │               │               │   │
│  │         └───────────────┘               │   │
│  │                                         │   │
│  │  Good privacy protection                │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  Recent Activity                    >   │   │
│  │                                         │   │
│  │  Camera: Instagram         2m ago       │   │
│  │  Location: Maps            15m ago      │   │
│  │  Microphone: WhatsApp      1h ago       │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │  App Permissions                    >   │   │
│  │                                         │   │
│  │  High-risk apps: 3                      │   │
│  │  Apps with camera access: 5             │   │
│  │  Apps with location access: 8           │   │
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
- **Alert**: #F44336 (Red)

### Typography
- **App Title**: Roboto Bold, 20sp
- **Section Headers**: Roboto Medium, 16sp
- **Card Content**: Roboto Regular, 14sp
- **Privacy Score**: Roboto Bold, 36sp
- **Bottom Navigation**: Roboto Medium, 12sp

### Components
1. **App Bar**: Material Design top app bar with app title and menu
2. **Privacy Score Card**: Circular progress indicator showing overall privacy score
3. **Recent Activity Card**: List of recent resource access events with timestamps
4. **App Permissions Card**: Summary of permission statistics with action button
5. **Bottom Navigation**: Material Design bottom navigation bar with 4 destinations

### Interactions
1. **Menu Button**: Opens overflow menu with additional options
2. **Privacy Score**: Tapping opens detailed breakdown of score calculation
3. **Recent Activity ">"**: Navigates to full activity log screen
4. **App Permissions ">"**: Navigates to app permissions management screen
5. **Bottom Navigation**: Switches between main app sections

### Accessibility Features
1. Content descriptions for all interactive elements
2. Sufficient color contrast for text readability
3. Support for screen readers
4. Touch targets of at least 48dp

### Responsive Behavior
- Cards adjust width based on screen size
- On larger screens, cards may display in a grid layout
- Content scales appropriately for different device densities
