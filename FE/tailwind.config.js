/** @type {import('tailwindcss').Config} */
export default {
  darkMode: "class",
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        "surface-container-high": "#222a3d",
        "on-tertiary": "#68000a",
        "primary": "#adc6ff",
        "surface-variant": "#2d3449",
        "on-tertiary-fixed": "#410004",
        "surface-container-low": "#131b2e",
        "surface-dim": "#0b1326",
        "on-error-container": "#ffdad6",
        "primary-fixed": "#d8e2ff",
        "on-primary-fixed-variant": "#004395",
        "on-secondary": "#182f59",
        "surface-container": "#171f33",
        "on-tertiary-fixed-variant": "#930013",
        "inverse-primary": "#005ac2",
        "on-surface-variant": "#c2c6d6",
        "inverse-on-surface": "#283044",
        "tertiary": "#ffb3ad",
        "background": "#0b1326",
        "tertiary-fixed-dim": "#ffb3ad",
        "primary-container": "#4d8eff",
        "on-tertiary-container": "#5c0008",
        "on-primary": "#002e6a",
        "tertiary-fixed": "#ffdad7",
        "on-error": "#690005",
        "surface-container-lowest": "#060e20",
        "secondary-fixed-dim": "#b1c6f9",
        "secondary-fixed": "#d8e2ff",
        "on-secondary-container": "#9fb5e7",
        "on-secondary-fixed": "#001a42",
        "secondary-container": "#304671",
        "on-background": "#dae2fd",
        "error": "#ffb4ab",
        "surface-container-highest": "#2d3449",
        "outline-variant": "#424754",
        "surface": "#0b1326",
        "outline": "#8c909f",
        "on-primary-fixed": "#001a42",
        "tertiary-container": "#ff5451",
        "surface-tint": "#adc6ff",
        "on-secondary-fixed-variant": "#304671",
        "surface-bright": "#31394d",
        "on-primary-container": "#00285d",
        "primary-fixed-dim": "#adc6ff",
        "on-surface": "#dae2fd",
        "inverse-surface": "#dae2fd",
        "secondary": "#b1c6f9",
        "error-container": "#93000a"
      },
      borderRadius: {
        "DEFAULT": "0.125rem",
        "lg": "0.25rem",
        "xl": "0.5rem",
        "full": "0.75rem"
      },
      fontFamily: {
        "headline": ["Manrope", "sans-serif"],
        "body": ["Manrope", "sans-serif"],
        "label": ["Manrope", "sans-serif"],
        "manrope": ["Manrope", "sans-serif"]
      }
    },
  },
  plugins: [],
  corePlugins: {
    preflight: false,
  },
}

