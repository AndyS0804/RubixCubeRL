import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { RoundedBoxGeometry } from 'three/examples/jsm/geometries/RoundedBoxGeometry.js'

// Same face order and facelet layout as the backend (Face.java / Geometry.java).
const FACES = 'URFDLB'

const COLORS: Record<string, number> = {
  U: 0xffffff,
  R: 0xc41e3a,
  F: 0x009e60,
  D: 0xffd500,
  L: 0xff6c00,
  B: 0x0051ba,
}

const NORMALS: Record<string, THREE.Vector3> = {
  U: new THREE.Vector3(0, 1, 0),
  R: new THREE.Vector3(1, 0, 0),
  F: new THREE.Vector3(0, 0, 1),
  D: new THREE.Vector3(0, -1, 0),
  L: new THREE.Vector3(-1, 0, 0),
  B: new THREE.Vector3(0, 0, -1),
}

function faceletPosition(face: string, row: number, col: number): [number, number, number] {
  switch (face) {
    case 'U': return [col - 1, 1, row - 1]
    case 'R': return [1, 1 - row, 1 - col]
    case 'F': return [col - 1, 1 - row, 1]
    case 'D': return [col - 1, -1, 1 - row]
    case 'L': return [-1, 1 - row, col - 1]
    default: return [1 - col, 1 - row, -1]
  }
}

const key = (x: number, y: number, z: number) => `${x},${y},${z}`

export class Cube3D {
  private readonly scene = new THREE.Scene()
  private readonly cubies: THREE.Mesh[] = []
  private readonly home = new Map<THREE.Mesh, THREE.Vector3>()
  private readonly stickers: THREE.Mesh[] = []

  constructor(container: HTMLElement) {
    const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
    renderer.setPixelRatio(window.devicePixelRatio)
    container.appendChild(renderer.domElement)

    const camera = new THREE.PerspectiveCamera(35, 1, 0.1, 100)
    camera.position.set(6, 5, 8)
    const controls = new OrbitControls(camera, renderer.domElement)
    controls.enablePan = false
    controls.minDistance = 7
    controls.maxDistance = 20

    this.build()

    new ResizeObserver(() => {
      const { clientWidth, clientHeight } = container
      renderer.setSize(clientWidth, clientHeight)
      camera.aspect = clientWidth / clientHeight
      camera.updateProjectionMatrix()
    }).observe(container)

    renderer.setAnimationLoop(() => {
      controls.update()
      renderer.render(this.scene, camera)
    })
  }

  private build() {
    const body = new RoundedBoxGeometry(0.98, 0.98, 0.98, 3, 0.08)
    const plastic = new THREE.MeshBasicMaterial({ color: 0x111111 })
    const byPosition = new Map<string, THREE.Mesh>()

    for (const x of [-1, 0, 1]) {
      for (const y of [-1, 0, 1]) {
        for (const z of [-1, 0, 1]) {
          const cubie = new THREE.Mesh(body, plastic)
          cubie.position.set(x, y, z)
          this.scene.add(cubie)
          this.cubies.push(cubie)
          this.home.set(cubie, cubie.position.clone())
          byPosition.set(key(x, y, z), cubie)
        }
      }
    }

    const square = new THREE.PlaneGeometry(0.84, 0.84)
    for (const face of FACES) {
      const normal = NORMALS[face]
      for (let row = 0; row < 3; row++) {
        for (let col = 0; col < 3; col++) {
          const sticker = new THREE.Mesh(square, new THREE.MeshBasicMaterial())
          sticker.position.copy(normal).multiplyScalar(0.492)
          sticker.quaternion.setFromUnitVectors(new THREE.Vector3(0, 0, 1), normal)
          byPosition.get(key(...faceletPosition(face, row, col)))!.add(sticker)
          this.stickers.push(sticker)
        }
      }
    }
  }

  /** Puts every cubie back in place and colors the stickers from the 54-facelet state. */
  paint(state: string) {
    for (const cubie of this.cubies) {
      cubie.position.copy(this.home.get(cubie)!)
      cubie.quaternion.identity()
    }
    this.stickers.forEach((sticker, i) => {
      (sticker.material as THREE.MeshBasicMaterial).color.setHex(COLORS[state[i]])
    })
  }

  /** Animates a move such as "R", "U'" or "F2". */
  turn(move: string, duration: number): Promise<void> {
    const axis = NORMALS[move[0]]
    const quarters = move.endsWith('2') ? 2 : move.endsWith("'") ? -1 : 1
    const angle = (-quarters * Math.PI) / 2
    const layer = this.cubies.filter((cubie) => Math.round(cubie.position.dot(axis)) === 1)

    const pivot = new THREE.Group()
    this.scene.add(pivot)
    for (const cubie of layer) pivot.attach(cubie)

    return new Promise((resolve) => {
      const start = performance.now()
      const step = () => {
        const t = Math.min((performance.now() - start) / duration, 1)
        pivot.setRotationFromAxisAngle(axis, angle * t * (2 - t))
        if (t < 1) {
          requestAnimationFrame(step)
          return
        }
        pivot.updateMatrixWorld()
        for (const cubie of layer) this.scene.attach(cubie)
        this.scene.remove(pivot)
        resolve()
      }
      requestAnimationFrame(step)
    })
  }
}
