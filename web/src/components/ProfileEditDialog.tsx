"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Dialog } from "@/components/Dialog";
import { ProfileAvatar } from "@/components/ProfileAvatar";
import { api } from "@/lib/api";
import { MAX_NICKNAME_LENGTH, type AvatarOption, type MyProfile } from "@/lib/types";

/** 글자 수 (이모지 한 개 = 한 글자, 서버와 같은 기준) */
const length = (s: string) => Array.from(s).length;

export function ProfileEditDialog(props: {
  open: boolean;
  me: MyProfile;
  onSave(nickname: string | null, avatar: string | null | undefined): Promise<void>;
  onClose(): void;
}) {
  return (
    <Dialog open={props.open} onClose={props.onClose}>
      <ProfileEditForm {...props} />
    </Dialog>
  );
}

function ProfileEditForm({ me, onSave, onClose }: Parameters<typeof ProfileEditDialog>[0]) {
  const [nickname, setNickname] = useState(me.nickname);
  const [avatar, setAvatar] = useState<string | null>(me.avatar);
  const [avatars, setAvatars] = useState<AvatarOption[]>([]);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.get<{ items: AvatarOption[] }>("/api/v1/avatars").then((res) => setAvatars(res.items)).catch(() => setAvatars([]));
  }, []);

  const trimmed = nickname.trim();
  const tooLong = length(trimmed) > MAX_NICKNAME_LENGTH;
  const valid = trimmed.length > 0 && !tooLong;
  const chosenImage = avatars.find((a) => a.key === avatar)?.imageUrl ?? (avatar === me.avatar ? me.profileImageUrl : null);

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!valid) return;
    setBusy(true);
    try {
      await onSave(trimmed === me.nickname ? null : trimmed, avatar === me.avatar ? undefined : avatar);
      onClose();
    } catch {
      // 실패 알림은 onSave 쪽에서 띄웠다. 고쳐서 다시 저장할 수 있게 열어 둔다
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="dialog-body" onSubmit={submit}>
      <h2 className="dialog-title">프로필 수정</h2>
      <div style={{ display: "flex", justifyContent: "center" }}>
        <ProfileAvatar nickname={trimmed || me.nickname} imageUrl={chosenImage} size={72} />
      </div>
      {avatars.length > 0 && (
        <div className="avatar-picker" role="radiogroup" aria-label="프로필 이미지">
          <button type="button" role="radio" aria-checked={avatar === null} aria-label="기본 (닉네임 첫 글자)"
            className={`avatar-option${avatar === null ? " selected" : ""}`} onClick={() => setAvatar(null)}>
            <ProfileAvatar nickname={trimmed || me.nickname} size={48} />
          </button>
          {avatars.map((a) => (
            <button key={a.key} type="button" role="radio" aria-checked={avatar === a.key} aria-label={a.key}
              className={`avatar-option${avatar === a.key ? " selected" : ""}`} onClick={() => setAvatar(a.key)}>
              <ProfileAvatar nickname={null} imageUrl={a.imageUrl} size={48} />
            </button>
          ))}
        </div>
      )}
      <label style={{ display: "flex", flexDirection: "column", gap: 6 }}>
        <span className="faint">닉네임</span>
        <input className="input" value={nickname} onChange={(e) => setNickname(e.target.value)} placeholder="닉네임" />
        <span className={tooLong ? "" : "faint"} style={{ fontSize: 12.5, color: tooLong ? "var(--danger)" : undefined }}>
          {length(trimmed)}/{MAX_NICKNAME_LENGTH}자{tooLong ? " · 10자까지 쓸 수 있어요" : " · 공용 컬렉션 멤버에게 보여요"}
        </span>
      </label>
      <div className="dialog-actions">
        <button type="button" className="btn" onClick={onClose}>취소</button>
        <button className="btn btn-primary" disabled={busy || !valid}>저장</button>
      </div>
    </form>
  );
}
