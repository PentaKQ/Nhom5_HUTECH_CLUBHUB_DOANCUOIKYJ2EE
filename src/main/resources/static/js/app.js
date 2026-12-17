function fillDemoAccount(email, password) {
    const userInput = document.getElementById('username');
    const passInput = document.getElementById('password');
    if (userInput && passInput) {
        userInput.value = email;
        passInput.value = password;
        userInput.focus();
    }
}
