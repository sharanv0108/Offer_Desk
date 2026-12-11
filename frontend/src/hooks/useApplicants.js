import { useEffect, useState } from 'react'

export default function useApplicants(driveId, fetchApplicants, fallbackError) {
  const [revision, setRevision] = useState(0)

  const [state, setState] = useState({
    driveId: null,
    revision: -1,
    students: [],
    error: '',
  })

  // Hide data from previous drives and superseded loading operations.
  const loading =
    state.driveId !== driveId || state.revision !== revision

  useEffect(() => {
    let active = true

    async function loadApplicants() {
      try {
        const students = await fetchApplicants(driveId)

        if (active) {
          setState({
            driveId,
            revision,
            students,
            error: '',
          })
        }
      } catch (error) {
        if (active) {
          setState({
            driveId,
            revision,
            students: [],
            error: error?.message || fallbackError,
          })
        }
      }
    }

    loadApplicants()

    return () => {
      active = false
    }
  }, [driveId, fetchApplicants, fallbackError, revision])

  function reload() {
    setRevision((previous) => previous + 1)
  }

  return {
    students: loading ? [] : state.students,
    loading,
    error: loading ? '' : state.error,
    reload,
  }
}