import * as Yup from 'yup';

const verificationSchema = Yup.object().shape({
  email: Yup.string()
    .email('Debe ser un correo electrónico válido')
    .required('El correo electrónico es obligatorio'),
  code: Yup.string()
    .required('El código es obligatorio'),
});

export default verificationSchema;