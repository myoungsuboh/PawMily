<script setup lang="ts">
// SCREEN-03 마이 펫 (route: /my-pets)
// 1_spack.md 설명: "등록된 펫 목록을 표시하고 펫 프로필을 등록 및 수정하는 화면"
// 호출 API: API-01 POST /pets, API-02 PATCH /pets/{petId} (+ 목록 조회 DEC-09)
//   (문서의 호출 API 목록은 뒤섞여 있어 화면 설명 기준으로 재배정 — spec-conflicts.md 충돌 A-2)
//
// script 정렬: imports → state → 헬퍼 → computed → 라이프사이클
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 4)
import { onMounted, ref } from 'vue'

import { ApiError } from '@/api/client'
import { createPetApi, listPetsApi, updatePetApi } from '@/api/petApi'
import PageHeader from '@/components/PageHeader.vue'
import { useAuthStore } from '@/stores/authStore'
import type { Pet, PetGender } from '@/types/pet'

const auth = useAuthStore()

// 비동기 4상태 (skills/design/skeleton-empty-error-states.md 규칙 1)
const loading = ref(true)
const loadError = ref<string | null>(null)
const pets = ref<Pet[]>([])

const dialogOpen = ref(false)
const saving = ref(false)
const formError = ref<string | null>(null)
const editingId = ref<string | null>(null)

const form = ref({
  name: '',
  species: '',
  breed: '',
  birthDate: '',
  gender: 'UNKNOWN' as PetGender,
  neutered: false,
  personality: '',
  walkHabits: '',
  notes: '',
  medicalHistory: '',
})

const speciesOptions = ['강아지', '고양이', '기타']
const genderOptions: { title: string; value: PetGender }[] = [
  { title: '수컷', value: 'MALE' },
  { title: '암컷', value: 'FEMALE' },
  { title: '모름', value: 'UNKNOWN' },
]

const resetForm = (): void => {
  editingId.value = null
  formError.value = null
  form.value = {
    name: '',
    species: '',
    breed: '',
    birthDate: '',
    gender: 'UNKNOWN',
    neutered: false,
    personality: '',
    walkHabits: '',
    notes: '',
    medicalHistory: '',
  }
}

const load = async (): Promise<void> => {
  if (!auth.userId) return
  loading.value = true
  loadError.value = null
  try {
    pets.value = await listPetsApi(auth.userId)
  } catch (e) {
    // 규칙 3: 오류 상태는 재시도 버튼을 포함한다
    loadError.value = e instanceof ApiError ? e.message : '펫 목록을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

const openCreate = (): void => {
  resetForm()
  dialogOpen.value = true
}

const openEdit = (pet: Pet): void => {
  resetForm()
  editingId.value = pet.petId
  form.value = {
    name: pet.name,
    species: pet.species,
    breed: pet.breed ?? '',
    birthDate: pet.birthDate,
    gender: pet.gender,
    neutered: pet.neutered,
    personality: pet.personality ?? '',
    walkHabits: pet.walkHabits ?? '',
    notes: pet.notes ?? '',
    medicalHistory: pet.medicalHistory ?? '',
  }
  dialogOpen.value = true
}

const save = async (): Promise<void> => {
  if (!auth.userId) return
  formError.value = null
  saving.value = true
  try {
    const payload = {
      name: form.value.name,
      species: form.value.species,
      breed: form.value.breed || null,
      birthDate: form.value.birthDate,
      gender: form.value.gender,
      neutered: form.value.neutered,
      personality: form.value.personality || null,
      walkHabits: form.value.walkHabits || null,
      notes: form.value.notes || null,
      medicalHistory: form.value.medicalHistory || null,
    }
    if (editingId.value) {
      await updatePetApi(editingId.value, payload)
    } else {
      await createPetApi({ ...payload, ownerId: auth.userId })
    }
    dialogOpen.value = false
    await load()
  } catch (e) {
    // 4xx 는 이 화면이 인라인 처리 (http-client 규칙 5).
    // POL-07 위반 시 409 DUPLICATE_PET "이미 등록된 펫입니다" 가 그대로 보인다.
    formError.value = e instanceof ApiError ? e.message : '저장하지 못했습니다.'
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<template>
  <VContainer class="pa-4">
    <VRow>
      <VCol
        cols="12"
        md="8"
        class="mx-auto"
      >
        <PageHeader
          icon="mdi-paw"
          title="마이 펫"
          subtitle="우리 아이들을 소개해요"
        >
          <template #action>
            <VBtn
              color="primary"
              prepend-icon="mdi-plus"
              @click="openCreate"
            >
              펫 등록
            </VBtn>
          </template>
        </PageHeader>

        <!-- 로딩: 실제 콘텐츠와 같은 레이아웃의 스켈레톤 (규칙 2 — 레이아웃 점프 방지) -->
        <template v-if="loading">
          <VSkeletonLoader
            v-for="n in 2"
            :key="n"
            type="list-item-avatar-two-line"
            class="mb-3"
          />
        </template>

        <!-- 오류: 재시도 버튼 포함 (규칙 3) -->
        <VAlert
          v-else-if="loadError"
          type="error"
          variant="tonal"
        >
          {{ loadError }}
          <template #append>
            <VBtn
              variant="text"
              size="small"
              @click="load"
            >
              다시 시도
            </VBtn>
          </template>
        </VAlert>

        <!-- 빈 상태: 이유 + 행동 유도 (규칙 4 — 단순 'No data' 금지) -->
        <VCard
          v-else-if="pets.length === 0"
          variant="tonal"
          class="pa-8 text-center"
        >
          <VIcon
            icon="mdi-dog-side"
            size="64"
            color="primary"
            class="mb-4"
          />
          <div class="text-body-1 mb-2">
            아직 등록된 펫이 없어요
          </div>
          <div class="text-body-2 text-medium-emphasis mb-4">
            펫을 등록하면 시터에게 우리 아이를 정확히 알려줄 수 있어요
          </div>
          <VBtn
            color="primary"
            @click="openCreate"
          >
            첫 펫 등록하기
          </VBtn>
        </VCard>

        <!-- 성공 -->
        <VCard
          v-for="pet in pets"
          v-else
          :key="pet.petId"
          class="mb-3"
          variant="outlined"
        >
          <VCardItem>
            <template #prepend>
              <VAvatar
                color="primary"
                size="48"
              >
                <VImg
                  v-if="pet.profileImageUrl"
                  :src="pet.profileImageUrl"
                />
                <VIcon
                  v-else
                  icon="mdi-paw"
                />
              </VAvatar>
            </template>
            <VCardTitle>{{ pet.name }}</VCardTitle>
            <VCardSubtitle>
              {{ pet.species }}<span v-if="pet.breed"> · {{ pet.breed }}</span> · {{ pet.birthDate }}
            </VCardSubtitle>
            <template #append>
              <VBtn
                icon="mdi-pencil"
                variant="text"
                size="small"
                @click="openEdit(pet)"
              />
            </template>
          </VCardItem>
        </VCard>
      </VCol>
    </VRow>

    <!-- 등록/수정 폼 -->
    <VDialog
      v-model="dialogOpen"
      max-width="560"
      scrollable
    >
      <VCard>
        <VCardTitle>{{ editingId ? '펫 정보 수정' : '펫 등록' }}</VCardTitle>
        <VCardText>
          <VAlert
            v-if="formError"
            type="error"
            variant="tonal"
            class="mb-4"
          >
            {{ formError }}
          </VAlert>

          <VRow>
            <VCol
              cols="12"
              md="6"
            >
              <VTextField
                v-model="form.name"
                label="이름 *"
                counter="20"
                maxlength="20"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VCombobox
                v-model="form.species"
                :items="speciesOptions"
                label="종 *"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VTextField
                v-model="form.breed"
                label="품종"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VTextField
                v-model="form.birthDate"
                label="생년월일 *"
                type="date"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VSelect
                v-model="form.gender"
                :items="genderOptions"
                label="성별"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
              class="d-flex align-center"
            >
              <VSwitch
                v-model="form.neutered"
                label="중성화 완료"
                color="primary"
                hide-details
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VTextField
                v-model="form.personality"
                label="성격"
              />
            </VCol>
            <VCol
              cols="12"
              md="6"
            >
              <VTextField
                v-model="form.walkHabits"
                label="산책 습관"
              />
            </VCol>
            <VCol
              cols="12"
              md="12"
            >
              <VTextarea
                v-model="form.notes"
                label="주의할 점"
                rows="2"
                counter="500"
                maxlength="500"
              />
            </VCol>
            <VCol
              cols="12"
              md="12"
            >
              <VTextarea
                v-model="form.medicalHistory"
                label="병력 메모"
                rows="2"
                counter="500"
                maxlength="500"
              />
            </VCol>
          </VRow>
        </VCardText>
        <VCardActions>
          <VSpacer />
          <VBtn
            variant="text"
            :disabled="saving"
            @click="dialogOpen = false"
          >
            취소
          </VBtn>
          <VBtn
            color="primary"
            :loading="saving"
            @click="save"
          >
            저장
          </VBtn>
        </VCardActions>
      </VCard>
    </VDialog>
  </VContainer>
</template>

<style scoped></style>
