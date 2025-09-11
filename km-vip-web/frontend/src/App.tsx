import React from 'react';
import { BrowserRouter as Router, Route, Switch } from 'react-router-dom';
import NavBar from './components/NavBar';
import Footer from './components/Footer';
import Home from './pages/Home';
import RoleSelection from './components/RoleSelection';
import VerificationForm from './components/VerificationForm';

const App = () => {
    return (
        <Router>
            <NavBar />
            <Switch>
                <Route path="/" exact component={Home} />
                <Route path="/role-selection" component={RoleSelection} />
                <Route path="/verification" component={VerificationForm} />
            </Switch>
            <Footer />
        </Router>
    );
};

export default App;