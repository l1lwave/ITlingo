// Mascot and icons (ADR 0004).
//   import { Byte, Flame, FlameIcon, BoltIcon } from '../components/mascot';
//   <Byte mood="joy" size={180} label={t('mascot.label')} animated />   meaningful: role="img"
//   <Byte mood="oops" size={64} />                                     decorative: aria-hidden
//   <Flame width={230} animated />                                     streak-screen backdrop
//   <FlameIcon size={20} />  (colour via CSS `color`; pass `label` only if the icon has meaning)
export { default as Byte, type ByteMood } from './Byte';
export { default as Flame } from './Flame';
export { default as ByteFace } from './ByteFace';
export {
  BoltIcon,
  BookIcon,
  CheckIcon,
  ClockIcon,
  CodeIcon,
  FlameIcon,
  HomeIcon,
  StarIcon,
  TargetIcon,
  UserIcon,
  XIcon,
  type IconProps,
} from './icons';
