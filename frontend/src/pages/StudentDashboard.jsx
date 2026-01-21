import React, { useEffect, useState } from 'react';
import { authService, studentService } from '../services/api';
import { BookOpen, User, GraduationCap, Layout, LogOut, Calendar, ClipboardList } from 'lucide-react';

const StudentDashboard = () => {
    const [courses, setCourses] = useState([]);
    const [enrollments, setEnrollments] = useState([]);
    const [schedule, setSchedule] = useState([]);
    const [profile, setProfile] = useState(null);
    const [gpa, setGpa] = useState(0);
    const [loading, setLoading] = useState(true);
    const [view, setView] = useState('dashboard');

    useEffect(() => {
        const fetchData = async () => {
            try {
                // Fetch schedule and GPA as well
                const [coursesData, profileData, enrollmentsData, scheduleData, gpaData] = await Promise.all([
                    studentService.getCourses(),
                    studentService.getProfile(),
                    studentService.getEnrollments(),
                    studentService.getSchedule(),
                    studentService.getGPA()
                ]);
                setCourses(coursesData);
                setProfile(profileData);
                setEnrollments(enrollmentsData);
                setSchedule(scheduleData);
                setGpa(gpaData);
            } catch (err) {
                console.error("Error fetching student data", err);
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
            window.location.href = '/login'; // Force redirect anyway
        }
    };

    const handleDownloadReport = async () => {
        try {
            const blob = await studentService.downloadReport();
            const url = window.URL.createObjectURL(new Blob([blob]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', 'mon_rapport.pdf');
            document.body.appendChild(link);
            link.click();
            link.remove();
        } catch (error) {
            console.error("Download failed", error);
        }
    };

    const handleEnroll = async (courseId) => {
        try {
            await studentService.enrollInCourse(courseId);
            // Refresh data
            const [enrollmentsData, gpaData] = await Promise.all([
                studentService.getEnrollments(),
                studentService.getGPA()
            ]);
            setEnrollments(enrollmentsData);
            setGpa(gpaData);
            alert("Inscription réussie !");
        } catch (error) {
            console.error("Enrollment failed", error);
            alert("Erreur lors de l'inscription.");
        }
    };

    const isEnrolled = (courseId) => {
        return enrollments.some(e => e.course.id === courseId);
    };

    const variedTranslations = {
        'MONDAY': 'Lundi',
        'TUESDAY': 'Mardi',
        'WEDNESDAY': 'Mercredi',
        'THURSDAY': 'Jeudi',
        'FRIDAY': 'Vendredi',
        'SATURDAY': 'Samedi',
        'SUNDAY': 'Dimanche'
    };

    const formatTime = (timeArray) => {
        if (!timeArray) return '';
        // Handle array format [H, m] or string "HH:mm:ss"
        if (Array.isArray(timeArray)) {
            return `${timeArray[0].toString().padStart(2, '0')}:${timeArray[1].toString().padStart(2, '0')}`;
        }
        return timeArray.toString().substring(0, 5);
    };

    const translateDay = (day) => variedTranslations[day] || day;

    if (loading) return <div style={{ padding: '2rem' }}>Chargement...</div>;

    return (
        <div className="dashboard-layout">
            <aside className="sidebar">
                <h2 style={{ marginBottom: '2rem', color: '#059669' }}>Espace Étudiant</h2>
                <nav>
                    <button
                        className={`nav-item ${view === 'dashboard' ? 'active' : ''}`}
                        onClick={() => setView('dashboard')}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left' }}
                    >
                        <Layout size={20} /> Tableau de Bord
                    </button>
                    <button
                        className={`nav-item ${view === 'courses' ? 'active' : ''}`}
                        onClick={() => setView('courses')}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left' }}
                    ><BookOpen /> Mes Cours</button>
                    <button
                        className={`nav-item ${view === 'grades' ? 'active' : ''}`}
                        onClick={() => setView('grades')}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left' }}
                    ><GraduationCap /> Mes Notes</button>
                    <button
                        className={`nav-item ${view === 'schedule' ? 'active' : ''}`}
                        onClick={() => setView('schedule')}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left' }}
                    ><Calendar /> Emploi du Temps</button>
                    <button
                        className={`nav-item ${view === 'profile' ? 'active' : ''}`}
                        onClick={() => setView('profile')}
                        style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left' }}
                    ><User /> Profil</button>

                    <div style={{ marginTop: '2rem', borderTop: '1px solid #e2e8f0', paddingTop: '1rem' }}>
                        <button
                            className="nav-item"
                            onClick={handleLogout}
                            style={{ border: 'none', background: 'none', width: '100%', cursor: 'pointer', textAlign: 'left', color: '#ef4444' }}
                        >
                            <LogOut /> Déconnexion
                        </button>
                    </div>
                </nav>
            </aside>

            <main className="main-content">
                <header style={{ marginBottom: '2rem' }}>
                    <h1>Bonjour, {profile?.user?.firstName}</h1>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <p className="text-muted">Bienvenue sur votre espace de formation.</p>
                        <button
                            className="btn-primary"
                            onClick={handleDownloadReport}
                            style={{ padding: '0.6rem 1.2rem', borderRadius: '8px', fontSize: '0.9rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                        >
                            <BookOpen size={18} /> Télécharger Rapport PDF
                        </button>
                    </div>
                </header>

                {view === 'profile' ? (
                    <section>
                        <h2>Mon Profil</h2>
                        <div className="card-grid" style={{ gridTemplateColumns: '1fr', maxWidth: '600px' }}>
                            <div className="course-card">
                                <div style={{ display: 'grid', gap: '1.5rem' }}>
                                    <div style={{ borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
                                        <label style={{ fontSize: '0.875rem', color: '#64748b', display: 'block', marginBottom: '0.25rem' }}>Nom Complet</label>
                                        <div style={{ fontSize: '1.125rem', fontWeight: '500' }}>{profile?.user?.firstName} {profile?.user?.lastName}</div>
                                    </div>
                                    <div style={{ borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
                                        <label style={{ fontSize: '0.875rem', color: '#64748b', display: 'block', marginBottom: '0.25rem' }}>Email</label>
                                        <div style={{ fontSize: '1.125rem' }}>{profile?.user?.email}</div>
                                    </div>
                                    <div style={{ borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
                                        <label style={{ fontSize: '0.875rem', color: '#64748b', display: 'block', marginBottom: '0.25rem' }}>Matricule</label>
                                        <div style={{ fontSize: '1.125rem', fontFamily: 'monospace' }}>{profile?.matricule}</div>
                                    </div>
                                    <div>
                                        <label style={{ fontSize: '0.875rem', color: '#64748b', display: 'block', marginBottom: '0.25rem' }}>Groupe</label>
                                        <div style={{ fontSize: '1.125rem' }}>
                                            <span className="badge" style={{ fontSize: '1rem' }}>{profile?.group?.name || 'Aucun'}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </section>
                ) : view === 'schedule' ? (
                    <section>
                        <h2>Mon Emploi du Temps</h2>
                        <div className="table-container">
                            <table className="data-table">
                                <thead>
                                    <tr>
                                        <th>Jour</th>
                                        <th>Heure</th>
                                        <th>Module</th>
                                        <th>Salle</th>
                                        <th>Formateur</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {schedule.length > 0 ? schedule
                                        .sort((a, b) => { // Basic sort by day/time could be improved
                                            const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
                                            return days.indexOf(a.dayOfWeek) - days.indexOf(b.dayOfWeek);
                                        })
                                        .map(sch => (
                                            <tr key={sch.id}>
                                                <td>{translateDay(sch.dayOfWeek)}</td>
                                                <td>{formatTime(sch.startTime)} - {formatTime(sch.endTime)}</td>
                                                <td>{sch.course?.title}</td>
                                                <td>{sch.classroom?.name}</td>
                                                <td>{sch.course?.trainer?.user?.firstName} {sch.course?.trainer?.user?.lastName}</td>
                                            </tr>
                                        )) : (
                                        <tr>
                                            <td colSpan="5" style={{ textAlign: 'center', padding: '2rem' }}>Aucun cours planifié.</td>
                                        </tr>
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>
                ) : view === 'grades' ? (
                    <section>
                        <h2>Mes Notes</h2>
                        <div className="table-container">
                            <table className="data-table">
                                <thead>
                                    <tr>
                                        <th>Module</th>
                                        <th>Code</th>
                                        <th>Note</th>
                                        <th>Remarque</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {enrollments.length > 0 ? enrollments.map(en => (
                                        <tr key={en.id}>
                                            <td>{en.course?.title}</td>
                                            <td>{en.course?.code}</td>
                                            <td>
                                                <span className={`grade-badge ${en.grade ? (en.grade.gradeValue >= 10 ? 'pass' : 'fail') : ''}`}>
                                                    {en.grade ? en.grade.gradeValue : 'N/A'}
                                                </span>
                                            </td>
                                            <td>{en.grade?.remark || '-'}</td>
                                        </tr>
                                    )) : (
                                        <tr>
                                            <td colSpan="4" style={{ textAlign: 'center', padding: '2rem' }}>Aucune note disponible.</td>
                                        </tr>
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>
                ) : view === 'courses' ? (
                    <section>
                        <h2>Mes Cours</h2>
                        <div className="card-grid">
                            {courses.length > 0 ? courses.map(course => (
                                <div key={course.id} className="course-card">
                                    <div className="badge">{course.code}</div>
                                    <h3 className="course-title" style={{ marginTop: '0.75rem' }}>{course.title}</h3>
                                    <p className="course-desc">{course.description}</p>
                                    {isEnrolled(course.id) ? (
                                        <div style={{ marginTop: '1rem', color: '#10b981', display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: '600' }}>
                                            <ClipboardList size={16} /> Inscrit
                                        </div>
                                    ) : (
                                        <button
                                            className="btn-login"
                                            style={{ marginTop: '1rem', padding: '0.6rem', fontSize: '0.9rem' }}
                                            onClick={() => handleEnroll(course.id)}
                                        >
                                            S'inscrire
                                        </button>
                                    )}
                                    <div style={{ fontSize: '0.8rem', color: '#64748b', marginTop: '1rem' }}>
                                        Formateur: {course.trainer?.user?.firstName} {course.trainer?.user?.lastName}
                                    </div>
                                </div>
                            )) : (
                                <p>Aucun cours inscrit pour le moment.</p>
                            )}
                        </div>
                    </section>
                ) : (
                    <div className="fade-in">
                        <section style={{ marginBottom: '3rem' }}>
                            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1.5rem' }}>
                                <div className="stat-card" style={{ background: 'white', padding: '1.5rem', borderRadius: '15px', boxShadow: 'var(--shadow)', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                    <div style={{ padding: '1rem', background: '#ecfdf5', borderRadius: '12px', color: '#059669' }}>
                                        <BookOpen size={24} />
                                    </div>
                                    <div>
                                        <div style={{ fontSize: '2rem', fontWeight: 'bold' }}>{courses.length}</div>
                                        <div className="text-muted">Cours disponibles</div>
                                    </div>
                                </div>
                                <div className="stat-card" style={{ background: 'white', padding: '1.5rem', borderRadius: '15px', boxShadow: 'var(--shadow)', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                    <div style={{ padding: '1rem', background: '#f0f9ff', borderRadius: '12px', color: '#0ea5e9' }}>
                                        <Calendar size={24} />
                                    </div>
                                    <div>
                                        <div style={{ fontSize: '2rem', fontWeight: 'bold' }}>{schedule.length}</div>
                                        <div className="text-muted">Séances Hebdo</div>
                                    </div>
                                </div>
                                <div className="stat-card" style={{ background: 'white', padding: '1.5rem', borderRadius: '15px', boxShadow: 'var(--shadow)', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                    <div style={{ padding: '1rem', background: '#fffbeb', borderRadius: '12px', color: '#f59e0b' }}>
                                        <GraduationCap size={24} />
                                    </div>
                                    <div>
                                        <div style={{ fontSize: '2rem', fontWeight: 'bold' }}>{gpa ? gpa.toFixed(2) : '0.00'}</div>
                                        <div className="text-muted">Moyenne Générale</div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section>
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
                                <h2>Aperçu des Cours</h2>
                                <button onClick={() => setView('courses')} style={{ background: 'none', border: 'none', color: 'var(--primary)', cursor: 'pointer' }}>Voir tout</button>
                            </div>
                            <div className="card-grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(250px, 1fr))' }}>
                                {courses.slice(0, 3).map(course => (
                                    <div key={course.id} className="course-card" style={{ opacity: 0.9 }}>
                                        <div className="badge">{course.code}</div>
                                        <h4 style={{ margin: '0.5rem 0' }}>{course.title}</h4>
                                    </div>
                                ))}
                            </div>
                        </section>
                    </div>
                )}
            </main>
        </div>
    );
};

export default StudentDashboard;
