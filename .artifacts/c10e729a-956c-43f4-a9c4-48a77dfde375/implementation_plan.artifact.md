# Implementation Plan - Refined Login Error Handling

Refine the login error handling in `MainActivity.java` to use `AlertDialog`s for network errors, missing accounts, and incorrect passwords, as per the new requirements.

## User Review Required

> [!NOTE]
> **Dialog Navigation Change**
> As per your new requirements, the "Account Not Found" dialog will no longer automatically redirect to the Registration screen. It will only close the dialog upon clicking "OK".

## Proposed Changes

### [Backend Logic]

#### [MODIFY] [MainActivity.java](file:///C:/Users/LENOVO/AndroidStudioProjects/NutriAi/app/src/main/java/com/example/nutriai/MainActivity.java)
- **Network Error**: Update `loginUser()` to show an `AlertDialog` instead of a `Toast` when `isNetworkAvailable()` returns false.
    - Title: "Network Error"
    - Message: "No internet connection.\nPlease check your internet and try again."
    - Button: "OK"
- **Custom Error Handling**: Refactor `handleLoginError()` and related helper methods:
    - **`ERROR_USER_NOT_FOUND`**:
        - Title: "Account Not Found"
        - Message: "You are not registered.\nPlease create an account first."
        - Button: "OK" (Closes dialog only).
    - **`ERROR_WRONG_PASSWORD`**:
        - Title: "Login Failed"
        - Message: "Incorrect password. Please try again."
        - Button: "OK"
    - **Generic Firebase Errors**: Show a standard `AlertDialog` with the exception message if the error code is not handled specifically.
- **Success Case**: Ensure "Login Successful" `Toast` and navigation to `HomeActivity` with `finish()` remains intact.

## Verification Plan

### Automated Tests
- Run `gradle_build` to ensure the project compiles after modifying the `AlertDialog` logic.

### Manual Verification
1. **Network Error**: Disable internet and click "Log In". Verify the "Network Error" dialog appears with the correct text.
2. **Account Not Found**: Enter an unregistered email and click "Log In". Verify the "Account Not Found" dialog appears. Confirm that clicking "OK" stays on the login page.
3. **Wrong Password**: Enter a registered email with an incorrect password. Verify the "Login Failed" dialog appears with the correct message.
4. **Success**: Enter correct credentials. Verify the "Login Successful" Toast and navigation to `HomeActivity`.
