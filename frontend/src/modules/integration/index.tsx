import type { AppModule } from '../../shared/module'
import HomePage from './pages/HomePage'

export { default as SearchBox } from './components/SearchBox'

/** The home page (dashboard) and, through SearchBox, the search in the menu. Integration builds this module. */
const module: AppModule = { path: '/', label: 'Home', Page: HomePage }
export default module
