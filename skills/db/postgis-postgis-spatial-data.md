---
name: "PostGIS 공간 데이터 설계 (GEOGRAPHY / LINESTRING / GIST)"
description: "PostgreSQL + PostGIS로 위치·경로·영역 데이터를 저장하고 쿼리하는 표준. 거리·반경 검색·폴리라인을 다루거나, GEOGRAPHY vs GEOMETRY·GIST 인덱스·ST_DWithin·JPA Spatial 매핑을 정할 때 읽는다. 키워드: postgis, ST_Distance, ST_Contains, ST_Within, ST_DWithin, geometry, geography, srid, ST_GeomFromText, LINESTRINGZM, GIST."
---

# PostGIS 공간 데이터 설계 (GEOGRAPHY / LINESTRING / GIST)

**ID:** `SKL-POSTGIS-SPATIAL-DATA`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** PostgreSQL + PostGIS로 위치·경로·영역 데이터를 저장하고 쿼리하는 표준. 거리·반경 검색·폴리라인을 다루거나, GEOGRAPHY vs GEOMETRY·GIST 인덱스·ST_DWithin·JPA Spatial 매핑을 정할 때 읽는다. 키워드: postgis, ST_Distance, ST_Contains, ST_Within, ST_DWithin, geometry, geography, srid, ST_GeomFromText, LINESTRINGZM, GIST.

---

## 지시사항 (Instructions)

1. 거리·면적 계산이 필요하면 GEOGRAPHY, 평면 연산이면 GEOMETRY 타입을 쓴다. GPS 위경도는 GEOGRAPHY(..., 4326).
2. 공간 컬럼에는 반드시 GIST 인덱스를 생성한다.
3. 반경 검색은 ST_DWithin으로 인덱스를 활용한다.
4. 경로는 LINESTRINGZM으로 시간·고도까지 저장한다.
5. 대량 raw 포인트 테이블은 월별로 파티셔닝하고, GIST 인덱스는 두지 않는다.

## 태그

`postgis` `ST_Distance` `ST_Contains` `ST_Within` `ST_DWithin` `geometry` `geography` `srid` `ST_GeomFromText` `LINESTRINGZM` `GIST` `postgis-spatial-data` `db` `ai-recommended`
