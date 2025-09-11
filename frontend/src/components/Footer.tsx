import React from 'react';

const Footer: React.FC = () => {
    return (
        <footer style={{ textAlign: 'center', padding: '1rem', background: '#f1f1f1' }}>
            <p>&copy; {new Date().getFullYear()} KM VIP Web. Todos los derechos reservados.</p>
        </footer>
    );
};

export default Footer;