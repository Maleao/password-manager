export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        terminal: {
          bg: '#080b0f',
          surface: '#0d1117',
          card: '#0f1923',
          border: '#1a2a1a',
          green: '#00ff41',
          'green-dim': '#00cc33',
          'green-dark': '#003311',
          'green-glow': 'rgba(0,255,65,0.15)',
          cyan: '#00ffff',
          red: '#ff3333',
          yellow: '#ffff00',
          muted: '#3a5a3a',
          text: '#c8ffc8',
        }
      },
      fontFamily: {
        mono: ['"JetBrains Mono"', '"Fira Code"', 'Consolas', 'monospace'],
      },
      boxShadow: {
        'green-glow': '0 0 20px rgba(0,255,65,0.3), 0 0 60px rgba(0,255,65,0.1)',
        'green-glow-sm': '0 0 10px rgba(0,255,65,0.2)',
        'input-focus': '0 0 0 1px #00ff41, 0 0 15px rgba(0,255,65,0.2)',
      },
      animation: {
        'blink': 'blink 1s step-end infinite',
        'scan': 'scan 8s linear infinite',
        'flicker': 'flicker 0.15s infinite',
        'typewriter': 'typewriter 2s steps(20) forwards',
        'glitch': 'glitch 3s infinite',
      },
      keyframes: {
        blink: {
          '0%, 100%': { opacity: '1' },
          '50%': { opacity: '0' },
        },
        scan: {
          '0%': { transform: 'translateY(-100%)' },
          '100%': { transform: 'translateY(100vh)' },
        },
        flicker: {
          '0%, 100%': { opacity: '1' },
          '50%': { opacity: '0.95' },
        },
        glitch: {
          '0%, 90%, 100%': { transform: 'translate(0)' },
          '92%': { transform: 'translate(-2px, 1px)' },
          '94%': { transform: 'translate(2px, -1px)' },
          '96%': { transform: 'translate(-1px, 2px)' },
        }
      }
    },
  },
  plugins: [],
}