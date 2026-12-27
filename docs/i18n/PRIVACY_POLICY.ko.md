# BayScope 개인정보처리방침

**발효일:** 2026년 12월  
**개발자:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, United Kingdom  
**연락처:** maanindersinghsidhu@gmail.com  
**패키지 ID:** `com.northfield.bayscope`

## 1. 오프라인 우선 디자인 및 로컬 데이터 저장소
BayScope는 기본적으로 오프라인으로 작동합니다. SAE J2012 결함 코드 디코딩, 프리즈 프레임 타당성 계산, 엔진룸 시각적 마모 아틀라스는 진단 항목을 서버로 전송하지 않고 기기에서 완전히 실행됩니다. 차량 프로필, 진단 세션, 시각적 베이 점검은 Android Room 및 Jetpack DataStore를 사용하여 기기에 로컬로 저장됩니다.

## 2. 선택적 AI 베이 사진 트리아지 (Pro 티어)
엔진룸 이미지를 명시적으로 촬영 또는 선택하고 [AI 베이 트리아지 실행]을 탭하면, 선택한 사진, 입력된 OBD-II 코드, 프리즈 프레임 요약, 선택적 관찰 메모가 TLS를 통해 Firebase AI Logic(`gemini-2.5-flash`)으로 전송되어 진단 점검 권장 사항을 생성합니다. 카메라 및 사진 선택 권한은 카메라나 갤러리를 탭할 때만 요청되며, 이미지는 광고 목적으로 판매되거나 BayScope에서 사용되지 않습니다.

## 3. 선택적 다기기 차고 동기화 (Pro 티어)
Google 로그인(Android Credential Manager를 통해) 및 Cloud Firestore 차고 동기화 활성화는 엄격히 선택 사항입니다. 테넌트 `bay-scope-22qfd`에 로그인하고 클라우드 동기화를 트리거하도록 선택한 경우, 이메일 주소, 사용자 UID, 차량 프로필, 저장된 진단 세션은 인증된 계정 경로 아래의 테넌트 격리된 Cloud Firestore 데이터베이스(`bay-scope`)에 저장되므로 여러 기기에서 차고 로그에 액세스할 수 있습니다. 언제든지 로그아웃하고 BayScope를 오프라인으로 계속 사용할 수 있습니다.

## 4. Google Play Billing 및 구독
Pro 구독 및 평생 업그레이드(`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`)는 Google Play Billing을 통해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드나 은행 계좌 정보를 수집하거나 저장하지 않습니다.

## 5. 내보내기, 백업 및 데이터 삭제
일반 텍스트 정비사 메모, CSV 로그, 정비사 핸오프 PDF 브리프, JSON 차고 백업은 내보내기를 시작할 때만 기기에서 생성됩니다. 앱 내 또는 Android 시스템 설정을 통해 언제든지 저장된 세션, 점검 또는 로컬 앱 데이터를 삭제할 수 있으며, 클라우드 동기화된 Firestore 레코드의 삭제를 요청하려면 maanindersinghsidhu@gmail.com으로 이메일을 보내주세요.

## 6. 아동 개인정보 보호 및 정책 업데이트
BayScope는 13세 미만의 아동을 대상으로 하지 않는 자동차 워크숍 도구입니다. 본 정책의 업데이트는 `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope`에 게시됩니다.
