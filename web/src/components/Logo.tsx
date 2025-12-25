/** 앱 아이콘과 같은 토스터 로고 (원본: iOS AppIcon 1024). public/icons 는 proxy 를 거치지 않는다 */
export function Logo({ size = 28 }: { size?: number }) {
  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img src="/icons/logo-128.png" alt="" width={size} height={size}
      style={{ borderRadius: size * 0.225, display: "block", flexShrink: 0 }} />
  );
}
