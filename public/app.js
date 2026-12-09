const form = document.querySelector("#login-form");
const message = document.querySelector("#message");

form.addEventListener("submit", (event) => {
  event.preventDefault();
  const email = document.querySelector("#email").value.trim();
  const password = document.querySelector("#password").value;

  if (email === "demo@medishop.test" && password === "Demo123!") {
    message.textContent = "Login successful";
    message.className = "success";
  } else {
    message.textContent = "Invalid email or password";
    message.className = "error";
  }
});
