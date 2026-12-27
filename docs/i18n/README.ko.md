# BayScope (`bay-scope`) - 한국어

OBD-II 결함 코드를 디코딩하고 점화플러그, 벨트, 엔진 누출을 나란히 검사하세요.

## 개요
BayScope는 DIY 정비사와 정비소 전문가를 위해 제작된 고급 오프라인 우선 자동차 진단 명령 데크입니다. 강력한 오프라인 SAE J2012 P/B/C/U 결함 코드 디코더와 프리즈 프레임 타당성 계산기, 그리고 대화형 엔진룸 마모 아틀라스를 결합합니다.

## 주요 기능
- **오프라인 SAE J2012 디코더**: 활성 인터넷 연결 없이 심각도 점수 및 확률 순위가 포함된 즉각적인 P/B/C/U 결함 코드 조회.
- **프리즈 프레임 타당성 계산기**: STFT/LTFT 연료 트림, 냉각수 예열 기울기, 충전 전압을 평가하여 숨겨진 진공 누출 또는 서모스탯 고장을 파악.
- **대화형 Bay 아틀라스**: 점화플러그 애자 퇴적물, 보조 벨트 균열, 유색 유체 누출 식별을 위한 시각적 비교 가이드.
- **세션 로깅 및 핸오프**: 진단 세션을 기록하고 깔끔한 일반 텍스트 또는 CSV 정비사 핸오프 메모를 내보내기.
- **Pro Gemini 2.5 Flash 트리아지 (Pro 티어)**: 결함 코드와 점화플러그 및 유체 상태를 상관시키는 멀티모달 AI 엔진룸 사진 분석.
- **다기기 차고 동기화**: Firebase Auth(Google 로그인) 및 Cloud Firestore를 통한 안전한 차량 함대 백업.
- **브랜드가 포함된 정비사 브리프**: 라이브 OBD 원격 측정과 주석이 달린 엔진룸 점검 사진을 결합한 종합 PDF 보고서 생성.

## 아키텍처 및 기술 스택
- **UI**: Jetpack Compose, Material 3, Barlow Condensed & JetBrains Mono 타이포그래피, 엣지 투 엣지 지원.
- **아키テク처**: 클린 MVVM, Kotlin Coroutines & Flow, Room 로컬 데이터베이스, DataStore 환경 설정.
- **듀얼 플레이버**: `foss`(100% 오픈소스, 추적기/독점 바이너리 없음) 및 `play`(Google Play Billing v8, Firebase Auth, Gemini AI).

## 개인정보처리방침
[BayScope 개인정보처리방침](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## 빌드 지침
```bash
# FOSS 디버그 APK 어셈블
./gradlew :app:assembleFossDebug

# 유닛 및 계측 테스트 실행
./gradlew :app:testFossDebugUnitTest
```

## 라이선스
Apache-2.0 © 2026 Northfield Software LTD.
