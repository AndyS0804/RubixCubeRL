import './style.css'
import { ApiError, applyMoves, createCube, resetCube, scrambleCube, type CubeState } from './api'
import { Cube3D } from './cube3d'

const SOLVED = [...'URFDLB'].map((face) => face.repeat(9)).join('')

const $ = <T extends HTMLElement>(selector: string) => document.querySelector<T>(selector)!

function createView() {
  try {
    return new Cube3D($('#view'))
  } catch (error) {
    $('#view').textContent = 'Cannot display the 3D view: enable WebGL (hardware acceleration) in your browser.'
    $('#status').textContent = 'WebGL unavailable'
    throw error
  }
}

const view = createView()
view.paint(SOLVED)
const status = $('#status')
let cubeId: string | undefined

function show(cube: CubeState) {
  cubeId = cube.id
  view.paint(cube.state)
  status.textContent = `${cube.solved ? 'Solved' : 'Scrambled'} · ${cube.moveCount} move(s)`
  $('#state').textContent = cube.state
}

async function animate(moves: string[], duration: number) {
  for (const move of moves) await view.turn(move, duration)
}

// Actions run one after the other so animations and API calls stay in order.
let queue = Promise.resolve()

function enqueue(action: (id: string) => Promise<void>) {
  queue = queue.then(async () => {
    try {
      $('#error').textContent = ''
      if (!cubeId) show(await createCube())
      await action(cubeId!)
    } catch (error) {
      // The backend keeps cubes in memory: after a restart, start over with a new one.
      if (error instanceof ApiError && error.status === 404) cubeId = undefined
      $('#error').textContent = error instanceof Error ? error.message : String(error)
    }
  })
}

function play(moves: string[]) {
  enqueue(async (id) => {
    const cube = await applyMoves(id, moves)
    await animate(moves, moves.length > 1 ? 150 : 250)
    show(cube)
  })
}

for (const suffix of ['', "'", '2']) {
  for (const face of 'URFDLB') {
    const button = document.createElement('button')
    button.textContent = face + suffix
    button.addEventListener('click', () => play([face + suffix]))
    $('#moves').appendChild(button)
  }
}

$('#scramble').addEventListener('submit', (event) => {
  event.preventDefault()
  const length = $<HTMLInputElement>('#length').valueAsNumber
  enqueue(async (id) => {
    const cube = await scrambleCube(id, length)
    view.paint(SOLVED) // a scramble starts from a solved cube
    await animate(cube.moves, 80)
    show(cube)
    $('#last-scramble').textContent = `Scramble: ${cube.moves.join(' ')}`
  })
})

$('#sequence-form').addEventListener('submit', (event) => {
  event.preventDefault()
  const moves = $<HTMLInputElement>('#sequence').value.trim().split(/\s+/).filter(Boolean)
  if (moves.length) play(moves)
})

$('#reset').addEventListener('click', () => enqueue(async (id) => show(await resetCube(id))))

window.addEventListener('keydown', (event) => {
  if (event.target instanceof HTMLInputElement || event.ctrlKey || event.metaKey || event.altKey) return
  const face = event.key.toUpperCase()
  if (face.length === 1 && 'URFDLB'.includes(face)) play([event.shiftKey ? `${face}'` : face])
})

enqueue(async () => {})
