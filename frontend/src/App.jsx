import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import StudentDashboard from './pages/StudentDashboard';
import TrainerDashboard from './pages/TrainerDashboard';
import { authService } from './services/api';

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const checkAuth = async () => {
      try {
        const userData = await authService.getCurrentUser();
        console.log("Session Check Result:", userData);
        if (userData && typeof userData === 'object' && userData.role) {
          console.log("Logged in with role:", userData.role);
          setUser(userData);
        } else {
          console.log("Invalid user data or no role found:", userData);
          setUser(null);
        }
      } catch (err) {
        console.log("No active session detected (401 or network error)");
        setUser(null);
      } finally {
        setLoading(false);
      }
    };
    checkAuth();
  }, []);

  if (loading) return <div>Initialisation...</div>;

  return (
    <Router>
      <Routes>
        <Route
          path="/login"
          element={!user ? (
            <LoginPage onLogin={setUser} />
          ) : (
            user.role === 'STUDENT' ? <Navigate to="/student" replace /> :
              user.role === 'TRAINER' ? <Navigate to="/trainer" replace /> :
                <div style={{ padding: '2rem', textAlign: 'center' }}>
                  <h2>Accès non autorisé</h2>
                  <p>Votre rôle ({user.role}) n'est pas autorisé sur cet espace.</p>
                  <a href="http://localhost:8081/admin/dashboard" style={{ color: '#6366f1' }}>Retour à l'administration</a>
                </div>
          )}
        />

        <Route
          path="/student/*"
          element={user?.role === 'STUDENT' ? <StudentDashboard /> : <Navigate to="/login" replace />}
        />

        <Route
          path="/trainer/*"
          element={user?.role === 'TRAINER' ? <TrainerDashboard /> : <Navigate to="/login" replace />}
        />

        <Route path="/" element={<Navigate to="/login" replace />} />

        <Route path="*" element={<div style={{ padding: '2rem' }}>Page non trouvée.</div>} />
      </Routes>
    </Router>
  );
}

export default App;
