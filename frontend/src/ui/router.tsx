import React from "react";
import { createBrowserRouter, RouterProvider } from "react-router-dom";
import App from "./App";
import GiftcardPage from "./pages/GiftcardPage";

const router = createBrowserRouter([
  { path: "/", element: <App /> },
  { path: "/wallet/:uid", element: <GiftcardPage userId={0} /> } // UID will be bound in a real wrapper
]);

export default function RootRouter() {
  return <RouterProvider router={router} />;
}