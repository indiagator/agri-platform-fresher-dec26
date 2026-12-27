import type { AppModule } from '../../shared/module'

/** The home page. Integration builds the dashboard and search here. */
function Page() {
  return <><h1>Agri Platform</h1><p>A bridge between India and farms in Russia: buy what they grow, move it, and find the people and machines it takes.</p></>
}

const module: AppModule = { path: '/', label: 'Home', Page }
export default module
