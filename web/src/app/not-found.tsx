import { Logo } from "@/components/Logo";
import Link from "next/link";

export default function NotFound() {
  return (
    <main className="center-page">
      <div className="card hero">
        <div className="big"><Logo size={64} /></div>
        <h1>페이지를 찾을 수 없어요</h1>
        <Link className="btn btn-primary" href="/links">내 링크로</Link>
      </div>
    </main>
  );
}
