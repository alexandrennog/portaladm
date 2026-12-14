import { getLandingPage } from "@/src/controllers/landing.controller";
import { LandingView } from "@/src/views/landing/LandingView";

export default function Home() {
  return <LandingView {...getLandingPage()} />;
}
