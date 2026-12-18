import type { ReactNode, SVGProps } from "react";

function Icon({ children, ...props }: SVGProps<SVGSVGElement> & { children: ReactNode }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth={2}
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      {...props}
    >
      {children}
    </svg>
  );
}

type Props = SVGProps<SVGSVGElement>;

export const CartIcon = (props: Props) => (
  <Icon {...props}>
    <circle cx="9" cy="20" r="1" />
    <circle cx="18" cy="20" r="1" />
    <path d="M2 3h3l2.6 11.4a2 2 0 0 0 2 1.6h7.9a2 2 0 0 0 2-1.6L21 7H6" />
  </Icon>
);

export const BoxIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M21 16V8l-9-5-9 5v8l9 5 9-5Z" />
    <path d="m3.3 7.5 8.7 5 8.7-5M12 21v-8.5M7.5 5.5l9 5" />
  </Icon>
);

export const ChartIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M3 3v18h18M8 17v-4M13 17V7M18 17v-7" />
  </Icon>
);

export const UsersIcon = (props: Props) => (
  <Icon {...props}>
    <circle cx="9" cy="8" r="4" />
    <path d="M2 21v-2a4 4 0 0 1 4-4h6a4 4 0 0 1 4 4v2M16 4a4 4 0 0 1 0 8M22 21v-2a4 4 0 0 0-3-3.9" />
  </Icon>
);

export const ChatIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M7.9 20A9 9 0 1 0 4 16.1L2 22Z" />
  </Icon>
);

export const ChevronIcon = (props: Props) => (
  <Icon {...props}>
    <path d="m9 18 6-6-6-6" />
  </Icon>
);

export const BriefcaseIcon = (props: Props) => (
  <Icon {...props}>
    <rect x="2" y="7" width="20" height="14" rx="2" />
    <path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M2 13h20" />
  </Icon>
);

export const RocketIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M12 15 9 12c2-5 6-9 12-9 0 6-4 10-9 12ZM9 12H4l3-4h5M12 15v5l4-3v-5M5 16c-2 1-2 5-2 5s4 0 5-2" />
  </Icon>
);

export const SettingsIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12" />
    <circle cx="16" cy="6" r="2" />
    <circle cx="10" cy="12" r="2" />
    <circle cx="18" cy="18" r="2" />
  </Icon>
);

export const SchoolIcon = (props: Props) => (
  <Icon {...props}>
    <path d="m2 9 10-5 10 5-10 5ZM6 11v5c3 3 9 3 12 0v-5M22 9v6" />
  </Icon>
);

export const HeadsetIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M4 14v-2a8 8 0 0 1 16 0v2" />
    <rect x="3" y="14" width="4" height="6" rx="1.5" />
    <rect x="17" y="14" width="4" height="6" rx="1.5" />
  </Icon>
);

export const CheckIcon = (props: Props) => (
  <Icon {...props}>
    <path d="m5 12 5 5 9-10" />
  </Icon>
);

export const CloseIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M6 6l12 12M18 6 6 18" />
  </Icon>
);

export const DatabaseIcon = (props: Props) => (
  <Icon {...props}>
    <ellipse cx="12" cy="5" rx="8" ry="3" />
    <path d="M4 5v14c0 1.7 3.6 3 8 3s8-1.3 8-3V5M4 12c0 1.7 3.6 3 8 3s8-1.3 8-3" />
  </Icon>
);

export const RefreshIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M20 11a8 8 0 0 0-14-4L4 9M4 4v5h5M4 13a8 8 0 0 0 14 4l2-2M20 20v-5h-5" />
  </Icon>
);

export const CloudIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M7 19a5 5 0 0 1-.5-10A6 6 0 0 1 18 10a4.5 4.5 0 0 1-.5 9ZM12 16v-5M9.5 13.5 12 11l2.5 2.5" />
  </Icon>
);

export const iconMap = {
  database: DatabaseIcon,
  refresh: RefreshIcon,
  cloud: CloudIcon,
  cart: CartIcon,
  box: BoxIcon,
  chart: ChartIcon,
  users: UsersIcon,
  rocket: RocketIcon,
  settings: SettingsIcon,
  school: SchoolIcon,
  headset: HeadsetIcon,
  briefcase: BriefcaseIcon,
};

export const HomeIcon = (props: Props) => (
  <Icon {...props}>
    <path d="m3 11 9-8 9 8M5 10v10h5v-6h4v6h5V10" />
  </Icon>
);

export const KeyIcon = (props: Props) => (
  <Icon {...props}>
    <circle cx="8" cy="15" r="4" />
    <path d="m11 12 9-9M16 7l3 3M14 9l2 2" />
  </Icon>
);

export const MenuIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M4 6h16M4 12h16M4 18h16" />
  </Icon>
);

export const ShoeIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M2 17v-5.500c0-.6.4-1.100 1-1.200l2.500-.5 2.200 2.200c.5.500 1.200.6 1.800.3L12 11l1.500 1.500c.9.900 2.100 1.400 3.300 1.500l3.200.3c1.100.1 2 1 2 2.100V17Z" />
    <path d="M2 20h20M9.500 14.500l1.500-1.500M12.500 15.500 14 14" />
  </Icon>
);

export const MailIcon = (props: Props) => (
  <Icon {...props}>
    <rect x="3" y="5" width="18" height="14" rx="2" />
    <path d="m3 7 9 6 9-6" />
  </Icon>
);

export const LockIcon = (props: Props) => (
  <Icon {...props}>
    <rect x="4" y="10" width="16" height="11" rx="2" />
    <path d="M8 10V7a4 4 0 0 1 8 0v3M12 14.500v2" />
  </Icon>
);

export const EyeIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M2 12s3.600-7 10-7 10 7 10 7-3.600 7-10 7S2 12 2 12Z" />
    <circle cx="12" cy="12" r="3" />
  </Icon>
);

export const EyeOffIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M3 3l18 18M10.600 6.100A9.700 9.700 0 0 1 12 6c6.400 0 10 6 10 6a17 17 0 0 1-3.200 3.800M6.500 7.600A16.800 16.800 0 0 0 2 12s3.600 7 10 7c1.600 0 3-.4 4.300-1M9.900 9.900a3 3 0 0 0 4.200 4.200" />
  </Icon>
);

export const ArrowLeftIcon = (props: Props) => (
  <Icon {...props}>
    <path d="M19 12H5M11 6l-6 6 6 6" />
  </Icon>
);
