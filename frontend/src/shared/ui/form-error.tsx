export const FormError = ({ error }: { error: Error | null }) =>
  error && (
    <p role="alert" className="rounded-control bg-alarm-mist px-4 py-3 text-alarm">
      {error.message}
    </p>
  )
