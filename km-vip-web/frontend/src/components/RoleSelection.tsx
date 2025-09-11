import React from 'react';
import { Formik, Form, Field, ErrorMessage } from 'formik';
import * as Yup from 'yup';

type RoleSelectionFormValues = {
    role: string;
};

const RoleSelection = () => {
    const initialValues: RoleSelectionFormValues = {
        role: ''
    };

    const validationSchema = Yup.object({
        role: Yup.string()
            .required('El rol es obligatorio')
    });

    const handleSubmit = (values: RoleSelectionFormValues) => {
        console.log('Rol seleccionado:', values.role);
    };

    return (
        <div>
            <h2>Selecciona un Rol</h2>
            <Formik
                initialValues={initialValues}
                validationSchema={validationSchema}
                onSubmit={handleSubmit}
            >
                <Form>
                    <div>
                        <label htmlFor="role">Rol:</label>
                        <Field as="select" name="role">
                            <option value="">Selecciona un rol</option>
                            <option value="admin">Administrador</option>
                            <option value="user">Usuario</option>
                        </Field>
                        <ErrorMessage name="role" component="div" />
                    </div>
                    <button type="submit">Enviar</button>
                </Form>
            </Formik>
        </div>
    );
};

export default RoleSelection;