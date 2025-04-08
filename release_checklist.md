# Play Store Release Checklist

## Pre-Release Testing

- [ ] Perform functional testing on all app features
  - [ ] Authentication (email/password and Google sign-in)
  - [ ] Resource access tracking
  - [ ] Dashboard and privacy score
  - [ ] Logs and filtering
  - [ ] App permissions management
  - [ ] Permission recommendations and audits
  - [ ] Export functionality
  - [ ] Settings and preferences

- [ ] Test on multiple device types and Android versions
  - [ ] Phone (small, medium, large screens)
  - [ ] Tablet
  - [ ] Android 8.0 (minimum supported version)
  - [ ] Android 10.0
  - [ ] Android 12.0
  - [ ] Android 13.0 (target version)

- [ ] Perform performance testing
  - [ ] Battery usage
  - [ ] Memory usage
  - [ ] CPU usage
  - [ ] Storage requirements

- [ ] Security testing
  - [ ] Authentication security
  - [ ] Data storage security
  - [ ] Permission handling

## App Bundle Preparation

- [ ] Update app version in build.gradle
  - [ ] versionCode: 1
  - [ ] versionName: "1.0.0"

- [ ] Configure app signing
  - [ ] Generate upload key
  - [ ] Configure signing in build.gradle
  - [ ] Secure keystore and passwords

- [ ] Optimize app size
  - [ ] Enable R8 code shrinking
  - [ ] Remove unused resources
  - [ ] Optimize images

- [ ] Build release APK/Bundle
  - [ ] Run `./gradlew bundleRelease`
  - [ ] Test signed release build

## Play Store Requirements

- [ ] Create developer account on Google Play Console
  - [ ] Pay one-time $25 registration fee
  - [ ] Complete account details and verification

- [ ] Prepare store listing
  - [ ] App name: "Privacy Guardian"
  - [ ] Short description (80 characters)
  - [ ] Full description
  - [ ] Feature graphic (1024x500)
  - [ ] App icon (512x512)
  - [ ] Screenshots (at least 2, recommended 8)
  - [ ] Promo video (optional)

- [ ] Set up app content details
  - [ ] Content rating questionnaire
  - [ ] Target audience and content
  - [ ] App category: Tools

- [ ] Configure pricing and distribution
  - [ ] Free app with no in-app purchases
  - [ ] Select countries for distribution
  - [ ] Consent to US export laws

- [ ] Provide privacy information
  - [ ] Link to privacy policy
  - [ ] Data collection disclosure
  - [ ] Complete Google Play Data safety section

## Compliance Requirements

- [ ] Ensure compliance with Google Play policies
  - [ ] Restricted permissions justification
  - [ ] Accessibility service usage justification
  - [ ] Usage stats access justification

- [ ] Prepare for policy review
  - [ ] Document legitimate use cases for sensitive permissions
  - [ ] Prepare demonstration video showing core functionality
  - [ ] Create detailed explanation of permission usage

- [ ] Address potential policy concerns
  - [ ] Ensure app doesn't claim to detect spyware/stalkerware
  - [ ] Avoid misleading security claims
  - [ ] Clearly communicate app limitations

## Post-Release Plan

- [ ] Monitor initial user feedback
- [ ] Prepare for quick bug-fix releases if needed
- [ ] Set up crash reporting
- [ ] Plan for feature updates based on user feedback

## Final Submission Checklist

- [ ] App bundle/APK is signed with release key
- [ ] All store listing materials are prepared
- [ ] Privacy policy and terms of service are published
- [ ] Content rating questionnaire is completed
- [ ] Data safety section is completed
- [ ] All required permissions are justified
- [ ] App has been tested on target devices
- [ ] Release notes are prepared
