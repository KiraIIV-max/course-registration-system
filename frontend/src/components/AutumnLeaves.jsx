import mapleLeaf from '../assets/autumn-maple-leaf.png';

// ======================================
// AUTUMN LEAVES SETTINGS — EDIT THESE
// ======================================

const LEAF_COUNT = 25;       // Number of falling leaves
const MIN_LEAF_SIZE = 55;   // Smallest leaf in pixels
const MAX_LEAF_SIZE = 90;   // Largest leaf in pixels

const FALL_SPEED = 28;      // Average falling duration (seconds)
const LEAF_OPACITY = 0.18; // Transparency (0 to 1)

// ======================================

const leaves = Array.from({ length: LEAF_COUNT }, (_, i) => ({
  id: i + 1,

  left: `${LEAF_COUNT === 1 ? 50 : (i / (LEAF_COUNT - 1)) * 94}%`,

  size:
    MIN_LEAF_SIZE +
    ((i * 17) % (MAX_LEAF_SIZE - MIN_LEAF_SIZE + 1)),

  delay: `${-i * 3.7}s`,

  duration: `${FALL_SPEED + (i % 4) * 2}s`,

  drift: `${i % 2 === 0 ? 35 : -35}px`,

  rotation: `${150 + (i % 4) * 25}deg`,

  opacity: LEAF_OPACITY,

  blur: i % 3 === 0 ? '1px' : '0px',
}));
export default function AutumnLeaves() {
  return (
    <div className="autumn-leaves" aria-hidden="true">
      {leaves.map((leaf) => (
        <span
          className="falling-leaf"
          key={leaf.id}
          style={{
            left: leaf.left,
            animationDelay: leaf.delay,
            animationDuration: leaf.duration,
            '--leaf-size': `${leaf.size}px`,
            '--leaf-drift': leaf.drift,
            '--leaf-rotation': leaf.rotation,
            '--leaf-opacity': leaf.opacity,
            '--leaf-blur': leaf.blur,
          }}
        >
          <img className="maple-leaf-image" src={mapleLeaf} alt="" draggable="false" />
        </span>
      ))}
    </div>
  );
}
