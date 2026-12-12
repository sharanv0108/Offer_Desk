export default function BrandLogo({ className = 'brand-logo' }) {
  return (
    <img
      className={className}
      src="/logo.svg"
      alt=""
      width={36}
      height={36}
      decoding="async"
    />
  )
}
