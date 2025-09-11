import * as Yup from 'yup';

const roleSelectionSchema = Yup.object().shape({
  role: Yup.string()
    .required('El rol es obligatorio')
    .oneOf(['admin', 'user', 'guest'], 'Rol no válido'),
});

export default roleSelectionSchema;