import { libraryList } from "@/api/service/library/library";
import { reviewData, reviewQuery } from "./data";

// eslint-disable-next-line import/prefer-default-export
export const getLibraryList = async () => {
  reviewData.value.loading = true;
  const data = await libraryList(reviewQuery.value);
  reviewData.value.data = data.rows;
  reviewQuery.value.total = data.total;
  reviewData.value.loading = false;
};
