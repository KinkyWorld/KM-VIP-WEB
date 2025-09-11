import React from 'react';
import RoleSelection from './RoleSelection';

export default { title: 'VIP/RoleSelection', component: RoleSelection };

export const Basic = () => (
  <div className="vip-card p-6 max-w-xl">
    <RoleSelection onCreated={() => {}} />
  </div>
);