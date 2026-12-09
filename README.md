# Offer Desk

Offer Desk is a simple, beginner-friendly React frontend for managing offers. This repository currently contains the initial frontend setup. Business features will be added in later iterations.

## Technology Stack

- React
- JavaScript (ES6+)
- JSX
- HTML5
- CSS3
- Vite
- React Router DOM
- ESLint
- npm

## Folder Structure

```text
Offer Desk/
├── .gitignore
├── README.md
├── backend/                  # Existing backend (not part of this frontend setup)
└── frontend/
    ├── public/
    │   └── favicon.svg
    ├── src/
    │   ├── assets/
    │   │   ├── images/
    │   │   └── icons/
    │   ├── components/
    │   │   ├── common/
    │   │   └── layout/
    │   │       ├── Navbar.jsx
    │   │       ├── Footer.jsx
    │   │       └── Layout.jsx
    │   ├── pages/
    │   │   ├── Home.jsx
    │   │   └── NotFound.jsx
    │   ├── routes/
    │   │   └── AppRoutes.jsx
    │   ├── services/
    │   ├── hooks/
    │   ├── context/
    │   ├── utils/
    │   ├── styles/
    │   │   ├── global.css
    │   │   ├── navbar.css
    │   │   └── footer.css
    │   ├── App.jsx
    │   └── main.jsx
    ├── index.html
    ├── package.json
    ├── package-lock.json
    ├── eslint.config.js
    └── vite.config.js
```

## Installation

Prerequisites:

- Node.js 20.19 or newer
- npm

From the project root, install the frontend dependencies:

```bash
cd frontend
npm install
```

## Development Commands

Start the development server:

```bash
npm run dev
```

Then open the URL printed in the terminal (usually `http://localhost:5173`).

Check the code with ESLint:

```bash
npm run lint
```

## Production Build Commands

Create an optimized production build:

```bash
npm run build
```

Preview the production build locally:

```bash
npm run preview
```

The build output is created in `frontend/dist`.
