import { Logo } from "@/components/Logo";
import type { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = {
  title: "토스터가 웹으로 이사했어요",
  description: "저장한 링크와 클립은 그대로예요. 같은 카카오 계정으로 웹에서 이어서 쓰세요.",
};

/**
 * 업데이트할 수 없는 구 Android 앱의 홈 카드("이주의 추천 사이트"·"이주의 링크")가 여는 안내.
 * 구 앱 안의 웹뷰에서 열리므로, 크롬으로 옮겨 여는 방법부터 알려준다 (웹뷰의 로그인·홈 화면 추가는 크롬과 따로 논다).
 */
export default function MovedPage() {
  return (
    <main className="center-page">
      <div className="card hero moved">
        <div className="big"><Logo size={64} /></div>
        <h1>토스터가 웹으로 이사했어요</h1>
        <p className="muted" style={{ margin: 0 }}>
          Android 앱은 더 이상 업데이트되지 않아요. 저장한 링크와 클립은 그대로 옮겨져 있어서,
          <strong> 같은 카카오 계정</strong>으로 로그인하면 바로 이어서 쓸 수 있어요.
        </p>

        <ol className="moved-steps">
          <li>
            <strong>크롬에서 열기</strong>
            <span className="faint">토스터 앱 안에서 보고 있다면, 아래 막대 맨 오른쪽의 인터넷 버튼을 눌러 주세요.</span>
          </li>
          <li>
            <strong>카카오로 로그인</strong>
            <span className="faint">앱에서 쓰던 카카오 계정 그대로요.</span>
          </li>
          <li>
            <strong>홈 화면에 추가</strong>
            <span className="faint">크롬 메뉴(⋮) → 홈 화면에 추가를 누르면 앱처럼 열 수 있어요.</span>
          </li>
        </ol>

        <Link className="btn btn-primary" style={{ height: 46 }} href="/login?returnTo=%2Flinks">토스터 웹 열기</Link>
        <p className="faint" style={{ margin: 0 }}>
          지금 앱도 당분간 그대로 쓸 수 있어요. 앱과 웹은 같은 데이터를 봐요.
        </p>
      </div>
    </main>
  );
}
