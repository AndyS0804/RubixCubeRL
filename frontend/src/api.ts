export interface CubeState {
  id: string
  state: string
  solved: boolean
  moveCount: number
}

export interface ScrambleResult extends CubeState {
  moves: string[]
}

export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

async function post<T>(path: string, body?: unknown): Promise<T> {
  const response = await fetch(`/api${path}`, {
    method: 'POST',
    headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  if (!response.ok) {
    const error = await response.json().catch(() => null)
    throw new ApiError(response.status, error?.error ?? `API error (${response.status})`)
  }
  return response.json() as Promise<T>
}

export const createCube = () => post<CubeState>('/cubes')
export const applyMoves = (id: string, moves: string[]) => post<CubeState>(`/cubes/${id}/moves`, { moves })
export const scrambleCube = (id: string, length: number) =>
  post<ScrambleResult>(`/cubes/${id}/scramble`, { length })
export const resetCube = (id: string) => post<CubeState>(`/cubes/${id}/reset`)
