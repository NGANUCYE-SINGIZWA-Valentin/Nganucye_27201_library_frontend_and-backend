import { useState } from "react";
import { Link } from "react-router";

export default function LoginPage() {
  const [message, setMessage] = useState("");

  function handleSubmit(event) {
    event.preventDefault();
    setMessage("Login is not connected to an authentication service.");
  }

  return (
    <section className="mx-auto mt-10 w-full max-w-sm" aria-labelledby="login-heading">
      <h1
        className="mb-8 text-center text-4xl font-bold text-blue-600"
        id="login-heading"
      >
        Login
      </h1>
      <form className="flex flex-col gap-4" onSubmit={handleSubmit}>
        <label className="flex flex-col gap-2" htmlFor="username">
          <span>Username</span>
          <input
            autoComplete="username"
            className="rounded-lg border border-gray-500 px-3 py-2"
            id="username"
            name="username"
            placeholder="Enter your username"
            required
            type="text"
          />
        </label>
        <label className="flex flex-col gap-2" htmlFor="password">
          <span>Password</span>
          <input
            autoComplete="current-password"
            className="rounded-lg border border-gray-500 px-3 py-2"
            id="password"
            name="password"
            placeholder="Enter your password"
            required
            type="password"
          />
        </label>
        <button
          className="rounded-lg bg-gray-500 px-4 py-2 text-white hover:bg-gray-600"
          type="submit"
        >
          Login
        </button>
      </form>
      {message && (
        <p className="mt-4 text-sm" role="status">
          {message}
        </p>
      )}
      <p className="mt-6 text-center">
        <Link className="text-blue-600 underline" to="/office">
          Office Management
        </Link>
      </p>
    </section>
  );
}