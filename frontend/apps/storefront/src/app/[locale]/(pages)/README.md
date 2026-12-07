Pages of the storefront live in this route group, which shares the loading boundary (`loading.tsx`). The catch-all
route `../[...rest]` is outside the group on purpose: a loading boundary streams the page with status 200 before
`notFound()` runs, so unknown addresses would not get a 404 status.
