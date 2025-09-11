# KM VIP Web Project

## Descripción
Este proyecto es una aplicación web desarrollada con React, que permite a los usuarios seleccionar un rol y verificar su información. Utiliza Formik para la gestión de formularios y Yup para la validación de datos.

## Estructura del Proyecto
El proyecto está organizado de la siguiente manera:

```
km-vip-web
├── frontend
│   ├── src
│   │   ├── App.tsx                # Punto de entrada de la aplicación React
│   │   ├── index.tsx              # Renderiza el componente principal en el DOM
│   │   ├── components
│   │   │   ├── NavBar.tsx         # Componente de la barra de navegación
│   │   │   ├── Footer.tsx         # Componente del pie de página
│   │   │   ├── RoleSelection.tsx   # Componente para seleccionar un rol
│   │   │   └── VerificationForm.tsx # Componente para verificar información
│   │   ├── pages
│   │   │   └── Home.tsx           # Página principal de la aplicación
│   │   ├── forms
│   │   │   ├── schemas
│   │   │   │   ├── roleSelectionSchema.ts # Esquema de validación para RoleSelection
│   │   │   │   └── verificationSchema.ts  # Esquema de validación para VerificationForm
│   │   │   └── types.ts            # Tipos utilizados en los formularios
│   │   └── types
│   │       └── index.ts            # Tipos e interfaces generales
│   ├── package.json                 # Configuración de npm
│   ├── tsconfig.json                # Configuración de TypeScript
│   └── vite.config.ts               # Configuración de Vite
├── demo
│   └── src
│       └── main
│           └── java
│               └── com
│                   └── example
│                       └── demo
│                           └── web
│                               └── HealthController.java # Controlador en Java
└── README.md                        # Documentación del proyecto
```

## Instalación
Para instalar las dependencias del proyecto, navega a la carpeta `frontend` y ejecuta:

```
npm install
```

## Ejecución
Para iniciar la aplicación en modo de desarrollo, ejecuta:

```
npm run dev
```

## Contribuciones
Las contribuciones son bienvenidas. Si deseas contribuir, por favor abre un issue o envía un pull request.

## Licencia
Este proyecto está bajo la Licencia MIT.