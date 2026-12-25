const REPOSITORY = 'https://github.com/RavanIsmayilov/ledgercore'

export const DemoNotice = () => (
  <p className="bg-forest px-4 py-2.5 text-center text-sm text-lime-mist">
    Sample company, simulated in your browser.{' '}
    <a href={REPOSITORY} className="text-lime underline underline-offset-4">
      Run the real ledger
    </a>
  </p>
)
