# OrangeHRM Login Test Case

## Test Objective
Automate and validate the login functionality of the OrangeHRM demo site using Selenium and Chrome.

## Test Steps
1. Launch Chrome browser and maximize window.
2. Navigate to https://opensource-demo.orangehrmlive.com/web/index.php/auth/login
3. Wait until the login page is fully loaded.
4. Locate the username input field (`input[name='username']`).
5. Enter username: `Admin`
6. Locate the password input field (`input[name='password']`).
7. Enter password: `admin123`
8. Locate and click the login button (`button[type='submit']`).
9. Wait for navigation to complete.
10. Validate login by checking:
    - URL contains `/dashboard`
    - Dashboard header element (`h6.oxd-text.oxd-text--h6.oxd-topbar-header-breadcrumb-module`) is visible
11. Capture a screenshot after successful login.

## Error Handling
- If any element is not found, retry once with explicit wait.
- If login fails, capture a screenshot and log the error message.

## Output
- Log each step execution status (PASS/FAIL).
- Return final result as SUCCESS if login is successful, otherwise FAILURE.
- Save screenshots for error and success cases.

## Credentials
- Username: `Admin`
- Password: `admin123`

## Validation
- Successful login is confirmed by dashboard visibility and URL.
