import React, { useState, useEffect } from 'react';
import { trainerService } from '../services/api';
import { ArrowLeft, Save, X } from 'lucide-react';

const TrainerStudentList = ({ course, onBack }) => {
    const [enrollments, setEnrollments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [editingGrade, setEditingGrade] = useState(null);
    const [formData, setFormData] = useState({ value: '', remark: '' });

    useEffect(() => {
        const fetchEnrollments = async () => {
            try {
                const data = await trainerService.getCourseEnrollments(course.id);
                setEnrollments(data);
            } catch (err) {
                console.error("Error fetching enrollments", err);
            } finally {
                setLoading(false);
            }
        };
        fetchEnrollments();
    }, [course.id]);

    const handleEditClick = (enrollment) => {
        setEditingGrade(enrollment);
        setFormData({
            value: enrollment.grade?.gradeValue || '',
            remark: enrollment.grade?.remark || ''
        });
    };

    const handleSave = async (e) => {
        e.preventDefault();
        try {
            const updatedEnrollment = await trainerService.submitGrade(
                editingGrade.id,
                parseFloat(formData.value),
                formData.remark
            );

            setEnrollments(enrollments.map(en => en.id === updatedEnrollment.id ? updatedEnrollment : en));
            setEditingGrade(null);
        } catch (err) {
            alert("Erreur lors de l'enregistrement de la note");
            console.error(err);
        }
    };

    if (loading) return <div>Chargement des étudiants...</div>;

    return (
        <div className="student-list-view">
            <button className="btn-back" onClick={onBack} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem', background: 'none', border: 'none', color: '#059669', cursor: 'pointer', fontWeight: 'bold' }}>
                <ArrowLeft size={18} /> Retour aux cours
            </button>

            <header style={{ marginBottom: '2rem' }}>
                <h2>Étudiants de : {course.title}</h2>
                <p className="text-muted">Gestion des notes et évaluations.</p>
            </header>

            <div className="table-container">
                <table className="data-table">
                    <thead>
                        <tr>
                            <th>Matricule</th>
                            <th>Nom</th>
                            <th>Prénom</th>
                            <th>Note</th>
                            <th>Remarque</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        {enrollments.length > 0 ? enrollments.map(en => (
                            <tr key={en.id}>
                                <td>{en.student?.matricule}</td>
                                <td>{en.student?.user?.lastName}</td>
                                <td>{en.student?.user?.firstName}</td>
                                <td>
                                    <span className={`grade-badge ${en.grade ? (en.grade.gradeValue >= 10 ? 'pass' : 'fail') : ''}`}>
                                        {en.grade ? en.grade.gradeValue : 'N/A'}
                                    </span>
                                </td>
                                <td>{en.grade?.remark || '-'}</td>
                                <td>
                                    <button
                                        onClick={() => handleEditClick(en)}
                                        className="btn-action"
                                    >
                                        Modifier
                                    </button>
                                </td>
                            </tr>
                        )) : (
                            <tr>
                                <td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>Aucun étudiant inscrit à ce cours.</td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>

            {editingGrade && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h3>Saisir une note: {editingGrade.student?.user?.firstName} {editingGrade.student?.user?.lastName}</h3>
                            <button onClick={() => setEditingGrade(null)}><X /></button>
                        </div>
                        <form onSubmit={handleSave}>
                            <div className="form-group">
                                <label>Note</label>
                                <input
                                    type="number"
                                    step="0.25"
                                    min="0"
                                    max="20"
                                    value={formData.value}
                                    onChange={(e) => setFormData({ ...formData, value: e.target.value })}
                                    required
                                />
                            </div>
                            <div className="form-group">
                                <label>Remarque</label>
                                <textarea
                                    value={formData.remark}
                                    onChange={(e) => setFormData({ ...formData, remark: e.target.value })}
                                    placeholder="Facultatif"
                                />
                            </div>
                            <div className="modal-footer">
                                <button type="button" onClick={() => setEditingGrade(null)} className="btn-secondary">Annuler</button>
                                <button type="submit" className="btn-primary"><Save size={18} /> Enregistrer</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default TrainerStudentList;
