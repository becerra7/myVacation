# Screen: signin

- **Purpose:** Authenticate with Google before using the app.
- **Layout:** centered column — app name/logo, one-line tagline, `PrimaryButton`
  "Continue with Google". Warm background gradient (background → surfaceVariant).
- **States:** idle, signing-in (button shows loading), error (inline message).
- **Data bindings:** `SignInWithGoogleUseCase`, `ObserveCurrentUserUseCase`.
- **fingerprint:** signin-v1
