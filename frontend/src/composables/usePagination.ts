import { reactive, toRefs } from 'vue'

/**
 * Shared pagination composable.
 * @param fetchFn - Function that fetches data, called with current page/size.
 * @param defaultSize - Default page size.
 */
export function usePagination(
  fetchFn: () => Promise<void>,
  defaultSize = 20
) {
  const state = reactive({
    page: 1,
    size: defaultSize,
    total: 0,
    loading: false,
  })

  const handlePageChange = (page: number) => {
    state.page = page
    fetchFn()
  }

  const handleSizeChange = (size: number) => {
    state.size = size
    state.page = 1
    fetchFn()
  }

  const reset = () => {
    state.page = 1
    fetchFn()
  }

  return {
    ...toRefs(state),
    handlePageChange,
    handleSizeChange,
    reset,
  }
}
