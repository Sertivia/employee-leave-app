# Employee Leave App — PT Teknologi Maju

Contoh project untuk skenario training **GitLab CI/CD + SonarCloud**
(DevSecOps — Sertivia Training Center).

## Deskripsi
Aplikasi REST API sederhana untuk pengajuan dan approval cuti karyawan,
dibangun dengan **Java 17 + Spring Boot 3 + Maven**, memakai database
H2 in-memory agar mudah dijalankan tanpa setup tambahan.

## Menjalankan aplikasi secara lokal
```bash
mvn spring-boot:run
```
Aplikasi berjalan di `http://localhost:8080`.

## Endpoint API

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/api/leave-requests` | Ajukan cuti baru |
| GET | `/api/leave-requests` | Lihat semua pengajuan cuti |
| GET | `/api/leave-requests/{id}` | Lihat detail satu pengajuan |
| PUT | `/api/leave-requests/{id}/approve` | Setujui cuti |
| PUT | `/api/leave-requests/{id}/reject` | Tolak cuti |

Contoh request:
```bash
curl -X POST http://localhost:8080/api/leave-requests \
  -H "Content-Type: application/json" \
  -d '{
        "employeeName": "Budi Santoso",
        "startDate": "2026-08-20",
        "endDate": "2026-08-22",
        "reason": "Annual leave"
      }'
```

## Menjalankan unit test + coverage
```bash
mvn test
```
Report coverage (JaCoCo) dihasilkan di `target/site/jacoco/jacoco.xml`,
otomatis dibaca oleh SonarCloud.

## Setup GitLab CI/CD + SonarCloud

1. Buat project baru di [sonarcloud.io](https://sonarcloud.io), import dari GitLab.
2. Catat **Organization Key** (contoh: `pt-teknologi-maju`) dan generate **Token**.
3. Di GitLab: **Settings → CI/CD → Variables**, tambahkan:
   - `SONAR_TOKEN` (masked)
   - `SONAR_HOST_URL` = `https://sonarcloud.io`
4. Push project ini ke repository GitLab — pipeline `.gitlab-ci.yml`
   otomatis jalan dengan 3 stage: `build → test → sonarcloud-check`.
5. Jika ada isu Blocker/Critical, Quality Gate akan **FAILED** dan
   merge request otomatis diblokir.

## Sesi demo "kode bermasalah"
Folder `training-demo/BadPracticeExample.java.txt` berisi contoh kode
dengan pelanggaran umum (hardcoded credential, SQL injection, resource
leak, cognitive complexity tinggi, empty catch block) — dipakai untuk
mendemonstrasikan bagaimana SonarCloud mendeteksi dan memblokir isu-isu
tersebut. Lihat instruksi penggunaan di dalam file tersebut.
