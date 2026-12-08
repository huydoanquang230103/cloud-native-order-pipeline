# SPRINT EXECUTION PLAN (02/12/2026 – 06/12/2026) — JAVA SPRING BOOT EDITION

Mục tiêu: Củng cố Kafka & Redis, học React từ gốc (không vibe mù), dựng Lab K8s (Kind) + mô phỏng AWS local (LocalStack) trong 5 ngày để cập nhật CV cuối tuần và phỏng vấn tuần sau. Backend thống nhất dùng **Java + Spring Boot 4.2.0 (Java 25)** (`order-service` & `worker-service`) + **PostgreSQL** + **Redis**.

---

## 0. AGENT GUARDRAILS & COLLABORATION RULES (BẮT BUỘC TUÂN THỦ)
1. **Không tự ý cài đặt/thay đổi cấu hình hệ thống lớn khi chưa báo cáo:** Luôn kiểm tra máy trước, liệt kê tool còn thiếu và chờ xác nhận trước khi cài đặt mới.
2. **Chế độ học React (Huy chọn: AI code + giải thích chi tiết):** Với `/frontend`, agent **viết code** (Vite + TypeScript) và **giải thích sâu** từng phần (component/props/state/useEffect/re-render/cleanup, TypeScript, fetch + multipart), rồi kiểm tra bằng câu hỏi để Huy tự giải thích lại. Huy **học, không tự code** ở bước này (lựa chọn học tập của Huy; nếu Huy muốn chuyển sang No-Vibe/tự code thì báo agent).
3. **Giữ tính thực tế & minh bạch hồ sơ:** K8s (Kind) và AWS (LocalStack) phục vụ mục tiêu nắm nền tảng, làm lab thực hành và giải thích kiến trúc rõ ràng khi phỏng vấn; không bịa kinh nghiệm production ngoài thực tế.
4. **Dọn dẹp tài nguyên sau test:** Luôn kèm lệnh dừng/xóa sạch container, cluster Kind và network/volume sau khi test để tránh tốn RAM/CPU máy local.

---

## 1. TRẠNG THÁI TIẾN ĐỘ

- [x] **Phase 0: Pre-Flight System & Tool Audit** — Đã kiểm tra hệ thống (`Java 25`, `Maven 3.10.2`, `Node 26.12.1`, `pnpm 12.15.0`, `Docker 29.9.3`, `kubectl`) và cài đặt `kind 0.33.0`, `aws 2.43.1`, `awslocal 0.23.0`.
- [x] **Ngày 1 (02/12): Kafka + Redis + Postgres + LocalStack S3 + Spring Boot Core** — Hoàn tất `docker-compose.yml`, `order-service`, `worker-service`, đã test E2E (upload S3, Kafka event, Redis idempotency skip, Retry + DLT).
- [ ] **Ngày 2 (03/12): React từ cơ bản — AI code + giải thích** — Agent khởi tạo `frontend/` (Vite + TypeScript) và viết từng phần (`OrderForm`, `OrderTable`, `StatusBadge`, `useOrders` với `fetch` + `AbortController` + cleanup), sau đó **giải thích chi tiết** (component/props/state/useEffect/re-render/cleanup, TypeScript, fetch + multipart) và kiểm tra bằng câu hỏi để Huy tự giải thích lại. Huy **học, không tự code** (theo lựa chọn học tập của Huy).
- [ ] **Ngày 3 (04/12): Kubernetes (Kind) Từ Nền Tảng Docker** — Multi-stage Dockerfile, `infra/kind/kind-config.yaml`, `infra/k8s/`, Ingress, Probes, `kubectl scale` / `rollout undo`.
- [ ] **Ngày 4 (05/12): Mô Phỏng AWS Local Với LocalStack** — Hoàn thiện IAM/Secrets Manager/S3 trên K8s (`host.docker.internal:4566`), kiểm thử `teardown.ps1`.
- [ ] **Ngày 5 (06/12): Đóng Gói Repo, Cập Nhật CV & Luyện Phỏng Vấn** — Hoàn thiện `README.md`, CV Patch, bộ 15–20 câu Q&A phỏng vấn.

---

## 2. LỆNH HỮU ÍCH KHI LÀM VIỆC TRONG DỰ ÁN

- Bật hạ tầng Docker: `.\scripts\up-compose.ps1`
- Dọn dẹp toàn bộ container/volume/Kind cluster: `.\scripts\teardown.ps1`
- Kiểm tra S3 LocalStack: `docker exec order-localstack awslocal s3 ls s3://order-attachments --recursive`
- Kiểm tra Redis keys: `docker exec order-redis redis-cli KEYS "*"`
