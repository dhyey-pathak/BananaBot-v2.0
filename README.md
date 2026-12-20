# 🍌 Bananabot 5.0

### Ask me whatever want bruh.

**A different kind of AI assistant. Powered by Google Gemini.**

Bananabot is a creative, reasoning-focused AI chatbot designed to tackle everything from everyday questions to complicated programming, mathematics, science and creative tasks.

Built with a distinctive banana-inspired paper-grunge aesthetic, Bananabot combines an unconventional personality with a powerful AI experience.

---

## ✨ Features

- 🧠 **AI Intelligence** — Powered by Google's Gemini API.
- 💬 **Smart Conversations** — Context-aware conversations with session history.
- ⚡ **Deep Reasoning** — Configurable thinking modes for challenging prompts.
- 📝 **Long Prompts** — Designed to handle detailed and complex instructions.
- 💻 **Programming Assistance** — Help with coding, debugging and technical questions.
- 🌍 **Multilingual Support** — Communicate in different languages.
- 🎨 **Unique Interface** — Banana-themed paper-grunge visual identity.
- 📱 **Responsive Design** — Designed for desktop, tablet and mobile.
- 🔐 **Secure API Integration** — Server-side API key management.

## 🎨 The Bananabot Experience

Bananabot isn't designed to look like every other AI chatbot.

Its visual identity features:

- Vintage paper textures.
- Torn newspaper aesthetics.
- Animated banana illustrations.
- Hand-drawn doodles.
- Banana-yellow accents.
- Dark charcoal and warm cream surfaces.
- Expressive typography and subtle animations.

### The Homepage

> **Jai baba Dhyey ki!**
>
> Ask me whatever want bruh

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| HTML5 | Website structure |
| CSS3 | Styling and animations |
| JavaScript | Frontend functionality |
| Node.js | Backend runtime |
| Express.js | API server |
| Google Gemini | AI engine |
| Google GenAI SDK | Gemini integration |
| LowDB | Local conversation storage |

---

## 📂 Project Structure

```text
Bananabot-5.0/
│
├── public/
│   └── index.html
│
├── data/
│   └── db.json
│
├── server.js
├── package.json
├── .env.example
├── .gitignore
├── BANANABOT_SYSTEM_INSTRUCTIONS.md
└── README.md
```

## 🚀 Getting Started

### Requirements

- Node.js 22 or newer.
- npm.
- A Google AI Studio API key.

### 1. Clone the repository

```bash
git clone YOUR_REPOSITORY_URL
```

```bash
cd Bananabot-5.0
```

### 2. Install dependencies

```bash
npm install
```

### 3. Configure environment variables

Create a `.env` file using `.env.example` as a template.

Add your Google Gemini API key:

```env
GEMINI_API_KEY=your_google_gemini_api_key
```

You can also configure the model:

```env
GEMINI_MODEL=your_available_gemini_model
```

Never expose your API key in frontend code or commit your `.env` file to GitHub.

### 4. Start Bananabot

```bash
npm start
```

Open:

```text
http://localhost:3000
```

---

## ⚙️ Configuration

The application supports configurable environment variables.

| Variable | Description |
|---|---|
| `GEMINI_API_KEY` | Google Gemini API key |
| `GEMINI_MODEL` | Gemini model selection |
| `PORT` | Server port |
| `MAX_MESSAGE_CHARS` | Maximum message length |
| `MAX_OUTPUT_TOKENS` | Maximum response tokens |
| `CORS_ORIGINS` | Allowed frontend origins |
| `GEMINI_DEEP_THINKING_LEVEL` | Deep reasoning configuration |
| `GEMINI_NORMAL_THINKING_LEVEL` | Normal reasoning configuration |

Refer to `.env.example` for available defaults.

## 🧠 Project Philosophy

Bananabot follows a simple philosophy:

**Don't run away from complicated questions.**

The goal is to build an assistant that:
- Takes difficult prompts seriously.
- Attempts multi-step problems.
- Understands conversational context.
- Helps users learn and create.
- Communicates uncertainty honestly.

No AI system is perfect, but Bananabot aims to make a genuine attempt at every reasonable question.

---

## 🔒 Security

- API keys are stored server-side.
- Environment variables are used for sensitive configuration.
- Basic request rate limiting is implemented.
- Security headers are configured.
- Never publish credentials or private configuration files.

## 🗺️ Roadmap

Potential future improvements:

- [ ] Image understanding.
- [ ] Document and PDF uploads.
- [ ] Voice conversations.
- [ ] Web search integration.
- [ ] Advanced code execution workflows.
- [ ] Persistent cloud database.
- [ ] User authentication.
- [ ] Customisation and personalisation.
- [ ] Additional Gemini model options.

These features are planned possibilities, not claims that they are already implemented.

---

## 👨‍💻 Creator

Created and developed by **Dhyey**.

Bananabot is an independent AI chatbot project built around experimentation, creativity and the ambition to make AI more accessible and enjoyable.

---

## 🍌 Final Words

Welcome to Bananabot.

No boring conversations. No unnecessary limitations. Just questions, ideas, creativity and AI.

**Jai baba Dhyey ki!**

*Ask me whatever want bruh.*

---

© 2026 Bananabot. All rights reserved.
