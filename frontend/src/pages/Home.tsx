import React from 'react';
import RoleSelection from '../components/RoleSelection';
import VerificationForm from '../components/VerificationForm';

const Home: React.FC = () => {
    return (
        <div>
            <h1>Bienvenido a la Página Principal</h1>
            <RoleSelection />
            <VerificationForm />
        </div>
    );
};

export default Home;