
const crypto = require("crypto");

function safeCompare(a, b) {
  const first = Buffer.from(String(a));
  const second = Buffer.from(String(b));

  return (
    first.length === second.length &&
    crypto.timingSafeEqual(first, second)
  );
}

function adminLogin(req, res) {
  const { username, password } = req.body || {};

  const expectedUsername = process.env.ADMIN_USERNAME;
  const expectedPassword = process.env.ADMIN_PASSWORD;

  if (!expectedUsername || !expectedPassword) {
    return res.status(500).json({
      error: "Admin login is not configured on the server."
    });
  }

  if (
    typeof username !== "string" ||
    typeof password !== "string" ||
    !safeCompare(username.trim(), expectedUsername) ||
    !safeCompare(password, expectedPassword)
  ) {
    return res.status(401).json({
      error: "Invalid username or password."
    });
  }

  // Demo login only: do not use this as production authentication.
  return res.status(501).json({
    error: "Secure admin sessions must be configured before accessing user data."
  });
}

module.exports = { adminLogin };
