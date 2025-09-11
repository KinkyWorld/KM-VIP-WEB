/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        userInput: "#D3F9D8",
        generate: "#CAF0F8",
        output: "#ADE8F4",
        addAssets: "#FFD8B8",
        vipGold: "#C6A969",
        vipInk: "#0E0E10"
      },
      fontFamily: {
        inter: ["Inter", "system-ui", "sans-serif"]
      },
      boxShadow: {
        vip: "0 8px 30px rgba(0,0,0,.12)"
      },
      borderRadius: {
        vip: "14px"
      }
    },
  },
  plugins: [],
}