# Notes App

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Node.js Version](https://img.shields.io/badge/node-%3E%3D16.0.0-brightgreen)](https://nodejs.org/)
[![React Version](https://img.shields.io/badge/react-18.2.0-blue)](https://reactjs.org/)

A notes application built with React and Spring Boot. Write and preview Markdown notes, organize them with tags, and search or export them.

## Features

### Core Functionality
- **Markdown Editor**: Write notes with full Markdown support and live preview
- **Tagging System**: Organize notes with custom tags for easy categorization
- **RESTful API**: Backend API for persistent note storage
- **Export Notes**: Download all notes as JSON for backup or migration

### New Features 
- ** Real-time Search**: Filter notes instantly by title or tags
- ** Dark Mode**: Toggle between light and dark themes with persistent preferences
- ** Responsive Design**: Modern UI that works on all screen sizes
- ** Performance**: Optimized rendering and state management
- ** Enhanced UI**: Beautiful, modern interface with smooth animations

## Prerequisites

Before you begin, ensure you have installed:
- **Node.js** (v16.0.0 or higher)
- **npm** (comes with Node.js)
- **JDK 25** for the Spring backend

## Getting Started

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/pycckuu225/webNotes.git
   cd webNotes/notes-app
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

### Running the Application

1. **Start the backend server** from the repository root
   ```bash
   cd notes-backend
   ./mvnw spring-boot:run
   ```
   The API listens on `http://127.0.0.1:8080`. H2 stores notes in `notes-backend/data/notes.mv.db`.

2. **Start the React app** from the repository root in another terminal
   ```bash
   cd notes-app
   npm start
   ```
   The app opens at `http://localhost:3000`. Sign in with username `admin` and initial password `admin`.

### Admin password

Use **Change password** on the main screen. After saving, sign in with the new password. Spring stores the password hash in `notes-backend/data/admin-password`. The app asks you to sign in again after reloading the page.

## Usage Guide

### Creating Notes
1. Click the **"+ New Note"** button in the sidebar
2. Write your content using Markdown syntax in the editor
3. Add an optional tag for organization
4. Click **" Save Note"** to persist your note

### Searching Notes
- Use the search bar at the top of the sidebar
- Search works across note titles and tags
- Results update in real-time as you type
- Click the ✕ button to clear the search

### Dark Mode
- Click the theme toggle button (🌙/☀️) in the top-right corner
- Your preference is automatically saved
- Theme persists across browser sessions

### Editing Notes
1. Click on any note in the sidebar to load it
2. Make your changes in the editor
3. Save to update the note

### Deleting Notes
- Click the (trash) icon on any note card
- Confirm the deletion in the dialog

### Exporting Notes
- Click **" Export"** in the sidebar
- All notes are downloaded as a timestamped JSON file
- Useful for backup or migration purposes

## API Endpoints

Requests to the notes API require HTTP Basic authentication. For local testing, use `curl -u admin http://127.0.0.1:8080/notes` and enter your password when prompted.

### GET /notes
- **Description**: Retrieve all notes
- **Response**: Array of note objects
- **Example**: `GET http://127.0.0.1:8080/notes`

### POST /notes
- **Description**: Create a new note
- **Request Body**: 
  ```json
  {
    "markdown": "# My Note\nContent here",
    "tag": "important"
  }
  ```
- **Response**: Created note object with ID and timestamp
- **Example**: `POST http://127.0.0.1:8080/notes`

### PUT /notes/:id
- **Description**: Update the Markdown and tag of an existing note
- **Request Body**: Same as `POST /notes`
- **Response**: Updated note or 404 if the note is missing

### DELETE /notes/:id
- **Description**: Delete a note by ID
- **Response**: 204 if deleted or 404 if the note is missing
- **Example**: `DELETE http://127.0.0.1:8080/notes/1`

## Project Structure

```
notes-app/
├── public/
│   └── index.html              # Main HTML file for React app
├── src/
│   ├── components/
│   │   ├── SearchBar.js        # Search component
│   │   ├── SearchBar.css       # Search styles
│   │   ├── ThemeToggle.js      # Dark mode toggle
│   │   └── ThemeToggle.css     # Theme toggle styles
│   ├── utils/
│   │   └── localStorage.js     # LocalStorage utilities
│   ├── App.js                  # Main React component
│   ├── App.css                 # App styles with theme support
│   ├── index.js                # React app entry point
│   └── index.css               # Global styles
├── server.js                   # Original Express server
├── package.json                # Project dependencies and scripts
├── README.md                   # This file
├── LICENSE                     # MIT License
├── .gitignore                  # Git ignore rules
└── package-lock.json           # Dependency lock file
```

## Markdown Support

The editor supports standard Markdown syntax:

- **Headers**: `# H1`, `## H2`, `### H3`
- **Bold**: `**bold text**`
- **Italic**: `*italic text*`
- **Lists**: `- item` or `1. item`
- **Links**: `[text](url)`
- **Code**: `` `inline code` `` or ` ```code block``` `
- **Quotes**: `> quote`
- And more!

## Technologies Used

### Frontend
- **React** 18.2.0 - UI library
- **react-markdown** 10.1.0 - Markdown rendering
- **CSS3** - Modern styling with CSS variables for theming

### Backend
- Spring Boot with Spring MVC and JDBC

### Storage
- H2 database on disk (server-side)
- LocalStorage (client-side backup)

## Deployment

### Backend Deployment
The backend defaults to local development. For deployment, configure its bind address, allowed frontend origin, and persistent database storage. Set the API URL in `App.js` to the deployed backend URL.

### Frontend Deployment
1. Build the production version:
   ```bash
   npm run build
   ```
2. Deploy the `build` folder to:
   - Vercel
   - Netlify
   - GitHub Pages
   - Any static hosting service

## Troubleshooting

### Port already in use
Stop the process using port 8080, or change `server.port` in the Spring configuration and update the API URL in `App.js`.

### CORS errors
Check that the frontend URL matches an allowed origin in the Spring `NotesController`. Local development uses port 3000.

### Notes not persisting
- Check that the backend server is running
- Verify the API endpoint URL in `App.js`
- Check browser console for error messages

### Dark mode not persisting
- Ensure localStorage is enabled in your browser
- Check browser privacy settings
- Clear cache and try again

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author

**chetx27**
- GitHub: [@chetx27](https://github.com/chetx27)
