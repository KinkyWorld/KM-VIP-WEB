import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import NavBar from './components/NavBar';
import Footer from './components/Footer';
import Home from './pages/Home';
import RoleSelection from './components/RoleSelection';
import VerificationForm from './components/VerificationForm';

const App = () => {
    return (
        <Router>
            <NavBar />
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/role-selection" element={<RoleSelection />} />
                <Route path="/verification" element={<VerificationForm />} />
            </Routes>
            <Footer />
        </Router>
    );
};

export default App;