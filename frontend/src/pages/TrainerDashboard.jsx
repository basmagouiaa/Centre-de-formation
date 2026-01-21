import React, { useEffect, useState } from 'react';
import { trainerService, authService } from '../services/api';
import { BookOpen, User, ClipboardList, Layout, LogOut, Mail, GraduationCap, Calendar } from 'lucide-react';
import TrainerStudentList from '../components/TrainerStudentList';

const TrainerDashboard = () => {
    const [courses, setCourses] = useState([]);
    const [profile, setProfile] = useState(null);
    const [successRates, setSuccessRates] = useState({});
    const [loading, setLoading] = useState(true);
    const [selectedCourse, setSelectedCourse] = useState(null);
    const [view, setView] = useState('dashboard'); // 'dashboard', 'modules', 'evaluations', 'profile'

    useEffect(() => {
        const fetchData = async () => {
            try {
                const [coursesData, profileData, ratesData] = await Promise.all([
                    trainerService.getCourses(),
                    trainerService.getProfile(),
                    trainerService.getAllSuccessRates()
                ]);
                setCourses(coursesData);
                setProfile(profileData);
                setSuccessRates(ratesData);
            } catch (err) {
                console.error("Error fetching trainer data", err);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    const handleLogout = async () => {
        try {
            await authService.logout();
            window.location.href = '/login';
        } catch (error) {
            console.error("Logout failed", error);
            window.location.href = '/login';
        }
    };

    if (loading) return <div style={{ padding: '2rem', textAlign: 'center' }}>
        <div className="loader">Chargement en cours...</div>
    </div>;

    const renderHeader = (title, subtitle) => (
        <header className="page-header" style={{ marginBottom: '2.5rem' }}>
            <h1 style={{ fontSize: '2.5rem', fontWeight: '800', background: 'linear-gradient(135deg, #059669 0%, #0d9488 100%)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent', marginBottom: '0.5rem' }}>
                {title}
            </h1>
            <p className="text-muted" style={{ fontSize: '1.1rem' }}>{subtitle}</p>
        </header>
    );

    const renderContent = () => {
        if (selectedCourse) {
            return <TrainerStudentList course={selectedCourse} onBack={() => setSelectedCourse(null)} />;
        }

        switch (view) {
            case 'profile':
                return (
                    <div className="fade-in">
                        {renderHeader("Mon Profil", "Gérez vos informations personnelles et votre compte.")}
                        <div className="profile-card" style={{ background: 'white', padding: '2.5rem', borderRadius: '20px', boxShadow: 'var(--shadow)', border: '1px solid var(--border)', maxWidth: '600px' }}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', marginBottom: '2rem' }}>
                                <div style={{ width: '80px', height: '80px', background: 'var(--primary)', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyCenter: 'center', color: 'white' }}>
                                    <User size={40} />
                                </div>
                                <div>
                                    <h2 style={{ margin: 0 }}>{profile?.user?.firstName} {profile?.user?.lastName}</h2>
                                    <span className="badge">Formateur</span>
                                </div>
                            </div>

                            <div style={{ display: 'grid', gap: '1.5rem' }}>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', color: 'var(--text-main)' }}>
                                    <Mail size={20} className="text-muted" />
                                    <span>{profile?.user?.email}</span>
                                </div>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', color: 'var(--text-main)' }}>
                                    <GraduationCap size={20} className="text-muted" />
                                    <span>Spécialité : {profile?.specialty?.name || 'N/A'}</span>
                                </div>
                            </div>

                            <button
                                onClick={handleLogout}
                                style={{ marginTop: '2.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem', background: '#fee2e2', color: '#dc2626', border: 'none', padding: '0.75rem 1.5rem', borderRadius: '10px', fontWeight: '600', cursor: 'pointer', transition: 'all 0.2s' }}
                                onMouseOver={(e) => e.target.style.background = '#fecaca'}
                                onMouseOut={(e) => e.target.style.background = '#fee2e2'}
                            >
                                <LogOut size={18} /> Déconnexion
                            </button>
                        </div>
                    </div>
                );
            case 'modules':
                return (
                    <div className="fade-in">
                        {renderHeader("Mes Modules", "Gérez vos cours et les notes des étudiants.")}
                        <div className="card-grid">
                            {courses.length > 0 ? courses.map(course => (
                                <div key={course.id} className="course-card" style={{ borderLeft: '4px solid var(--primary)' }}>
                                    <div className="badge">{course.code}</div>
                                    <h3 className="course-title" style={{ marginTop: '0.75rem' }}>{course.title}</h3>
                                    <p className="course-desc">{course.description}</p>
                                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.85rem', color: '#64748b', marginTop: '1rem' }}>
                                        <Calendar size={14} />
                                        <span>Session: {course.session?.name || 'Standard'}</span>
                                    </div>
                                    <div style={{ marginTop: '1rem', background: '#f8fafc', padding: '0.75rem', borderRadius: '8px' }}>
                                        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem', fontSize: '0.85rem' }}>
                                            <span className="text-muted">Taux de réussite</span>
                                            <span style={{ fontWeight: '600', color: (successRates[course.id] || 0) >= 50 ? '#10b981' : '#f59e0b' }}>
                                                {(successRates[course.id] || 0).toFixed(1)}%
                                            </span>
                                        </div>
                                        <div style={{ height: '6px', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                                            <div style={{ height: '100%', width: `${successRates[course.id] || 0}%`, background: (successRates[course.id] || 0) >= 50 ? '#10b981' : '#f59e0b', borderRadius: '3px' }}></div>
                                        </div>
                                    </div>
                                    <button
                                        className="btn-login"
                                        style={{ marginTop: '1.5rem', padding: '0.75rem', fontSize: '0.9rem', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem' }}
                                        onClick={() => setSelectedCourse(course)}
                                    >
                                        <ClipboardList size={16} /> Gérer les notes
                                    </button>
                                </div>
                            )) : (
                                <div style={{ textAlign: 'center', padding: '3rem', background: 'white', borderRadius: '1.5rem', gridColumn: '1 / -1' }}>
                                    <p className="text-muted">Aucun cours affecté pour le moment.</p>
                                </div>
                            )}
                        </div>
                    </div>
                );
            case 'dashboard':
                return (
                    <div className="fade-in">
                        {renderHeader(`Bonjour, ${profile?.user?.firstName}`, "Bienvenue sur votre espace formateur.")}

                        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '1.5rem', marginBottom: '3rem' }}>
                            <div className="stat-card" style={{ background: 'white', padding: '1.5rem', borderRadius: '15px', boxShadow: 'var(--shadow)', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                <div style={{ padding: '1rem', background: '#ecfdf5', borderRadius: '12px', color: '#059669' }}>
                                    <BookOpen size={24} />
                                </div>
                                <div>
                                    <div style={{ fontSize: '2rem', fontWeight: 'bold' }}>{courses.length}</div>
                                    <div className="text-muted">Modules Enseignés</div>
                                </div>
                            </div>
                            <div className="stat-card" style={{ background: 'white', padding: '1.5rem', borderRadius: '15px', boxShadow: 'var(--shadow)', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                <div style={{ padding: '1rem', background: '#dbeafe', borderRadius: '12px', color: '#3b82f6' }}>
                                    <User size={24} />
                                </div>
                                <div>
                                    <div style={{ fontSize: '2rem', fontWeight: 'bold' }}>Profile</div>
                                    <div className="text-muted">{profile?.specialty?.name || 'Spécialité'}</div>
                                </div>
                            </div>
                        </div>

                        <section>
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
                                <h2 style={{ fontSize: '1.25rem' }}>Modules Récents</h2>
                                <button onClick={() => setView('modules')} style={{ background: 'none', border: 'none', color: 'var(--primary)', cursor: 'pointer' }}>Voir tout</button>
                            </div>
                            <div className="card-grid">
                                {courses.slice(0, 2).map(course => (
                                    <div key={course.id} className="course-card" style={{ opacity: 0.8 }}>
                                        <div className="badge">{course.code}</div>
                                        <h3 className="course-title" style={{ marginTop: '0.75rem' }}>{course.title}</h3>
                                    </div>
                                ))}
                            </div>
                        </section>
                    </div>
                );
            case 'evaluations':
                return (
                    <div className="fade-in">
                        {renderHeader("Évaluations", "Suivi global des résultats des étudiants.")}
                        <div className="card-grid">
                            {courses.length > 0 ? courses.map(course => (
                                <div key={course.id} className="course-card" style={{ borderLeft: '4px solid #059669' }}>
                                    <div className="badge">{course.code}</div>
                                    <h3 className="course-title" style={{ marginTop: '0.75rem' }}>{course.title}</h3>
                                    <p className="course-desc">{course.description}</p>
                                    <div style={{ marginTop: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.85rem', color: '#64748b' }}>
                                        <User size={14} />
                                        <span>Groupe : {course.session?.name || 'Groupe Standard'}</span>
                                    </div>
                                    <button
                                        className="btn-login"
                                        style={{ marginTop: '1.5rem', padding: '0.75rem', fontSize: '0.9rem', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', background: '#059669', color: 'white' }}
                                        onClick={() => setSelectedCourse(course)}
                                    >
                                        <ClipboardList size={16} /> Noter les étudiants
                                    </button>
                                </div>
                            )) : (
                                <div style={{ textAlign: 'center', padding: '3rem', background: 'white', borderRadius: '1.5rem', gridColumn: '1 / -1' }}>
                                    <p className="text-muted">Aucun module à évaluer pour le moment.</p>
                                </div>
                            )}
                        </div>
                    </div>
                );
            default:
                return null;
        }
    };

    return (
        <div className="dashboard-layout" style={{ background: '#f1f5f9' }}>
            <aside className="sidebar" style={{ background: 'white', padding: '2rem 1.5rem', boxShadow: 'none', borderRight: '1px solid #e2e8f0' }}>
                <div style={{ marginBottom: '3rem', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                    <div style={{ width: '40px', height: '40px', background: 'var(--primary)', borderRadius: '12px', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white' }}>
                        <Layout size={24} />
                    </div>
                    <h2 style={{ margin: 0, fontSize: '1.25rem', fontWeight: '800', letterSpacing: '-0.025em' }}>CenterApp</h2>
                </div>

                <nav>
                    <button
                        className={`nav-item ${view === 'dashboard' ? 'active' : ''}`}
                        onClick={() => { setView('dashboard'); setSelectedCourse(null); }}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', display: 'flex', alignItems: 'center', gap: '0.75rem' }}
                    >
                        <Layout size={20} /> Tableau de Bord
                    </button>
                    <button
                        className={`nav-item ${view === 'modules' ? 'active' : ''}`}
                        onClick={() => { setView('modules'); setSelectedCourse(null); }}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', display: 'flex', alignItems: 'center', gap: '0.75rem' }}
                    >
                        <BookOpen size={20} /> Mes Modules
                    </button>
                    <button
                        className={`nav-item ${view === 'evaluations' ? 'active' : ''}`}
                        onClick={() => { setView('evaluations'); setSelectedCourse(null); }}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', display: 'flex', alignItems: 'center', gap: '0.75rem' }}
                    >
                        <ClipboardList size={20} /> Évaluations
                    </button>
                    <button
                        className={`nav-item ${view === 'profile' ? 'active' : ''}`}
                        onClick={() => { setView('profile'); setSelectedCourse(null); }}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', display: 'flex', alignItems: 'center', gap: '0.75rem' }}
                    >
                        <User size={20} /> Profil
                    </button>
                </nav>

                <div style={{ marginTop: 'auto', paddingTop: '2rem' }}>
                    <button
                        onClick={handleLogout}
                        className="nav-item"
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', display: 'flex', alignItems: 'center', gap: '0.75rem', color: '#ef4444' }}
                    >
                        <LogOut size={20} /> Déconnexion
                    </button>
                </div>
            </aside>

            <main className="main-content" style={{ padding: '3rem 4rem' }}>
                {renderContent()}
            </main>
        </div>
    );
};

export default TrainerDashboard;
