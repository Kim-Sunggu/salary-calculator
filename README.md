# 급여 계산기 (Android)

연봉 실수령액 · 시급/주휴수당 · 퇴직금 계산기. Kotlin + Jetpack Compose.

## 구조
- `app/src/main/java/.../calc/` — 계산 로직 (순수 Kotlin, UI와 분리)
  - `RateTable.kt` — **연도별 요율. 매년 이 파일만 갱신**
  - `IncomeTax.kt` — 근로소득 간이세액표 조회 (1,000만원 초과 구간 계산식 포함)
  - `SalaryCalculator.kt`, `HourlyCalculator.kt`, `SeveranceCalculator.kt`
- `app/src/main/resources/taxtable/2026.csv` — 소득세법 시행령 별표2(2026.2.27 개정) 원문 PDF에서 추출한 간이세액표
- `app/src/main/java/.../ui/` — Compose 화면, AdMob 배너

## 요율 출처 (2026 / 2027)
| 항목 | 2026 | 2027 |
|---|---|---|
| 국민연금 (근로자) | 4.75% | 5.0% |
| 건강보험 (근로자) | 3.595% | 3.595% |
| 장기요양 (건보료 대비) | 13.14% | 13.90% |
| 고용보험 (근로자) | 0.9% | 0.9% |
| 최저시급 | 10,320원 | 10,700원 |
| 국민연금 기준소득월액 | 41만~659만원 (2026.7~2027.6) | 동일(2027.7 변경 시 갱신) |

## 빌드 / 테스트
```bash
./gradlew :app:testDebugUnitTest        # 계산 로직 + 화면 테스트
./gradlew :app:recordRoborazziDebug     # 스크린샷 → app/screenshots/
./gradlew :app:assembleDebug            # APK → app/build/outputs/apk/debug/
```

## 출시 전 할 일
- `res/values/strings.xml`의 AdMob ID를 본인 ID로 교체 (현재 Google 테스트 ID)
- `applicationId` 확정, 서명 키 생성 후 `bundleRelease`
- 매년 1월/7월 `RateTable.kt` 갱신, 간이세액표 개정 시 CSV 교체
