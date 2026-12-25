import { createFileRoute, Link, redirect, useNavigate } from '@tanstack/react-router'
import { AuthLayout } from '@/features/auth/auth-layout'
import { RegisterForm } from '@/features/auth/register-form'
import { readSession } from '@/shared/api/session'

export const Route = createFileRoute('/register')({
  beforeLoad: () => {
    if (readSession()) throw redirect({ to: '/' })
  },
  component: RegisterPage,
})

function RegisterPage() {
  const navigate = useNavigate()
  return (
    <AuthLayout
      title="Open your books"
      footer={
        <>
          Already have an account?{' '}
          <Link to="/sign-in" className="font-semibold text-ink underline underline-offset-4">
            Sign in
          </Link>
        </>
      }
    >
      <RegisterForm onSignedIn={() => navigate({ to: '/' })} />
    </AuthLayout>
  )
}
