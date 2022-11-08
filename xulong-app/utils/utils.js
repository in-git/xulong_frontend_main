export const loadImage = (path, prefix= "../static/") => {
	return new URL(prefix + path,
		import.meta.url).href.toString();
}
