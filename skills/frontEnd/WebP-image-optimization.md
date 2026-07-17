---
name: "이미지 최적화 (Image Optimization)"
description: "WebP/AVIF 포맷·지연 로딩·반응형 이미지(srcset)·CDN 서빙으로 로딩 성능과 CLS를 개선하는 표준. 이미지를 추가하거나 LCP/CLS를 개선할 때 읽는다. 키워드: WebP, AVIF, lazy loading, srcset, picture, preload, fetchpriority, CLS, CDN."
---

# 이미지 최적화 (Image Optimization)

**ID:** `SKL-IMAGE-OPTIMIZATION`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** WebP/AVIF 포맷·지연 로딩·반응형 이미지(srcset)·CDN 서빙으로 로딩 성능과 CLS를 개선하는 표준. 이미지를 추가하거나 LCP/CLS를 개선할 때 읽는다. 키워드: WebP, AVIF, lazy loading, srcset, picture, preload, fetchpriority, CLS, CDN.

---

## 지시사항 (Instructions)

1. 프로덕션 이미지는 WebP(또는 AVIF)로 변환하고 <picture> 폴백을 제공한다.
2. 뷰포트 밖 이미지는 지연 로딩(loading='lazy')한다.
3. 히어로·LCP 이미지는 preload + loading='eager' + fetchpriority='high'로 즉시 로드한다.
4. srcset/sizes로 디바이스 DPR·뷰포트에 맞는 해상도를 제공한다.
5. 모든 이미지에 width/height(또는 aspect-ratio)를 명시해 CLS를 방지한다.

## 태그

`WebP` `AVIF` `lazy loading` `srcset` `picture` `preload` `fetchpriority` `CLS` `CDN` `webp` `avif` `lazy` `loading` `cdn` `image` `image-optimization` `frontEnd` `ai-recommended`
