import React from 'react';
import { Formik, Form, Field, ErrorMessage } from 'formik';
import * as Yup from 'yup';
import { VerificationFormValues } from '../forms/types';
import verificationSchema from '../forms/schemas/verificationSchema';

const VerificationForm: React.FC = () => {
    const initialValues: VerificationFormValues = {
        email: '',
        password: '',
    };

    const handleSubmit = (values: VerificationFormValues) => {
        console.log('Verification data submitted:', values);
        // Aquí puedes manejar la lógica de verificación
    };

    return (
        <Formik
            initialValues={initialValues}
            validationSchema={verificationSchema}
            onSubmit={handleSubmit}
        >
            <Form>
                <div>
                    <label htmlFor="email">Email</label>
                    <Field type="email" id="email" name="email" />
                    <ErrorMessage name="email" component="div" />
                </div>
                <div>
                    <label htmlFor="password">Password</label>
                    <Field type="password" id="password" name="password" />
                    <ErrorMessage name="password" component="div" />
                </div>
                <button type="submit">Verify</button>
            </Form>
        </Formik>
    );
};

export default VerificationForm;