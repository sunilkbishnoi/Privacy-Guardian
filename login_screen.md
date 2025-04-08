# Login Screen Mockup

```
┌─────────────────────────────────────────────────┐
│                                                 │
│                                                 │
│                  [App Logo]                     │
│                                                 │
│                Privacy Guardian                 │
│                                                 │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │              Email Address              │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │               Password                  │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │                 LOGIN                   │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│             Forgot Password?                    │
│                                                 │
│  ────────────────── OR ───────────────────     │
│                                                 │
│  ┌─────────────────────────────────────────┐   │
│  │                                         │   │
│  │         CONTINUE WITH GOOGLE            │   │
│  │                                         │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
│  Don't have an account? Sign Up                 │
│                                                 │
└─────────────────────────────────────────────────┘
```

## Design Elements

### Colors
- **Primary**: #1976D2 (Blue)
- **Secondary**: #4CAF50 (Green)
- **Background**: #FFFFFF (Light theme) / #121212 (Dark theme)
- **Text**: #212121 (Light theme) / #FFFFFF (Dark theme)
- **Accent**: #03DAC6

### Typography
- **App Title**: Roboto Bold, 24sp
- **Input Fields**: Roboto Regular, 16sp
- **Buttons**: Roboto Medium, 14sp
- **Links**: Roboto Medium, 14sp

### Components
1. **App Logo**: Shield icon with lock symbol representing privacy protection
2. **Email Field**: Material Design text input with email validation
3. **Password Field**: Material Design text input with password visibility toggle
4. **Login Button**: Filled button with rounded corners and elevation
5. **Google Sign-in Button**: Outlined button with Google logo
6. **Sign Up Link**: Text button with underline on hover

### Interactions
1. **Email Field**: Validates email format on input
2. **Password Field**: Shows/hides password with eye icon toggle
3. **Login Button**: Shows loading indicator when pressed
4. **Forgot Password**: Opens password reset flow
5. **Google Sign-in**: Launches Google authentication dialog
6. **Sign Up Link**: Navigates to registration screen

### Accessibility Features
1. Content descriptions for all interactive elements
2. Sufficient color contrast for text readability
3. Support for screen readers
4. Touch targets of at least 48dp

### Responsive Behavior
- Maintains layout proportions on different screen sizes
- Adjusts padding and margins for smaller screens
- Keyboard pushes up content instead of overlapping
