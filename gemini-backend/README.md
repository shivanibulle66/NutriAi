# NutriAI Gemini Backend

A standalone Node.js and Express backend service hosting the Google Gemini API food-label analysis for the NutriAI application, designed for deployment on Render.

## Prerequisites
- Node.js (v18 or higher)
- npm

## Security & Configuration
- **Gemini API Key**: Set `GEMINI_API_KEY` as an environment variable. Never commit API keys to version control.
- **Firebase Admin Auth**: Requires Firebase Admin credentials. On production platforms like Render, set the `GOOGLE_APPLICATION_CREDENTIALS` environment variable pointing to your Firebase service account JSON key file (securely stored on the host platform) or configure Firebase Application Default Credentials.
- **Project ID**: Configured for `nutriguideai-7c6bf`.

## Local Development
1. Install dependencies:
   ```bash
   npm install
   ```
2. Create a `.env` file for local testing (ignored by git):
   ```env
   PORT=3000
   GEMINI_API_KEY=your_gemini_api_key_here
   GOOGLE_APPLICATION_CREDENTIALS=path/to/serviceAccountKey.json
   ```
3. Start the server:
   ```bash
   npm start
   ```

## Testing Endpoints
- **Health Check**:
  ```bash
  curl http://localhost:3000/health
  ```
- **Analyze Food Label (Requires Bearer Token)**:
  ```bash
  curl -X POST http://localhost:3000/analyzeFoodLabel \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer <FIREBASE_ID_TOKEN>" \
    -d '{"extractedText": "Ingredients: Potatoes, Salt", "profile": {"name": "Shivani", "age": 25}}'
  ```

## Deploying to Render
1. Create a new **Web Service** on Render and connect your repository.
2. Set **Root Directory** to `gemini-backend`.
3. Set **Build Command** to `npm install`.
4. Set **Start Command** to `npm start`.
5. Add environment variables in Render Dashboard:
   - `GEMINI_API_KEY`: Your Gemini API key.
   - `GOOGLE_APPLICATION_CREDENTIALS`: (Or base64 encoded service account configuration supported by your hosting environment).
